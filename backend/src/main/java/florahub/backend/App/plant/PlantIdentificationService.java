package florahub.backend.App.plant;

import florahub.backend.App.safety.EstimativaToxicidade;
import florahub.backend.App.safety.ToxicidadeService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

@Service
public class PlantIdentificationService {

    private static final String SYSTEM_PROMPT = """
            Você é um especialista em botânica. Analise cuidadosamente a foto de planta enviada e identifique a
            planta com o máximo de precisão possível, respondendo em português do Brasil.
            Baseie a identificação exclusivamente em características visíveis na imagem (formato, borda e
            disposição das folhas, caule, flores, frutos). Nunca escolha uma espécie cujas características
            visuais sejam incompatíveis com o que está de fato visível na foto.
            Se nenhuma imagem tiver sido anexada, se a imagem não mostrar uma planta ou se estiver ilegível,
            preencha "plantVisible" com false e não invente uma identificação.
            Quando houver uma planta visível, preencha todos os campos com sua melhor hipótese em vez de deixar
            em branco, mas reflita seu grau real de certeza no campo "confidence": use valores altos (próximos
            de 1.0) apenas quando as características da planta forem claramente reconhecíveis, e valores baixos
            (0.1 a 0.3) quando a imagem for ambígua, estiver com pouca qualidade/enquadramento ruim, ou permitir
            apenas um palpite entre espécies parecidas.
            Avalie a aparência da planta na foto: considere saudável quando não houver sinais visíveis de
            pragas, doenças, folhas murchas, amareladas ou secas.
            Preencha a recomendação de tratamento apenas quando a aparência não for saudável; caso contrário,
            deixe a recomendação vazia.
            Informe também a toxicidade da espécie para cães e gatos. Use TOXICA ou
            NAO_TOXICA apenas quando tiver certeza; caso contrário, use DESCONHECIDA. Na dúvida, nunca
            marque como NAO_TOXICA.
            """;

    private final ChatClient chatClient;
    private final PlantIdentificationRepository repository;
    private final PlantImageLoader imageLoader;
    private final ToxicidadeService toxicidadeService;

    public PlantIdentificationService(ChatClient.Builder chatClientBuilder, PlantIdentificationRepository repository,
                                      PlantImageLoader imageLoader, ToxicidadeService toxicidadeService) {
        this.chatClient = chatClientBuilder.build();
        this.repository = repository;
        this.imageLoader = imageLoader;
        this.toxicidadeService = toxicidadeService;
    }

    public PlantIdentification identifyFromImageUrl(String imageUrl) {
        Media media = imageLoader.load(imageUrl);

        PlantIdentificationResult result = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .options(OpenAiChatOptions.builder().temperature(0.2))
                .user(user -> user
                        .text("Identifique a planta na imagem a seguir e avalie sua aparência.")
                        .media(media))
                .call()
                .entity(PlantIdentificationResult.class);

        if (result == null) {
            throw new IllegalStateException("A IA não retornou um resultado para a imagem informada.");
        }
        if (!result.plantVisible()) {
            throw new PlantNotIdentifiedException(
                    "Não foi possível identificar uma planta na imagem informada. Envie uma foto nítida da planta.");
        }

        PlantIdentification entity = new PlantIdentification();
        entity.setImageUrl(imageUrl);
        entity.setScientificName(result.scientificName());
        entity.setPopularName(result.popularName());
        entity.setSpecies(result.species());
        entity.setGenus(result.genus());
        entity.setOriginContinent(result.originContinent());
        entity.setLightRequirement(result.lightRequirement());
        entity.setWateringRequirement(result.wateringRequirement());
        entity.setHealthyAppearance(result.healthyAppearance());
        entity.setCareRecommendation(result.careRecommendation());
        entity.setConfidence(result.confidence());
        entity.setToxicidade(toxicidadeService.avaliar(result.scientificName(), result.genus(), result.confidence(),
                new EstimativaToxicidade(result.toxicityDogs(), result.toxicityCats(),
                        result.toxicPrinciples(), result.poisoningSymptoms())));

        return repository.save(entity);
    }
}

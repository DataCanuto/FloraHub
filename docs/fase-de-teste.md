# FloraHub: desenvolvimento da fase de teste

> Identificação de plantas por foto e retorno de informações com fonte, com foco em casas com cães e gatos.

## 1. Objetivo desta fase

No protótipo (pasta [`UX/`](../UX)), a jornada principal parece simples: **a pessoa tira uma foto, o app diz qual é a planta e como cuidar dela**. São poucas telas, um botão e um resultado.

A fase de teste existia para responder se essa simplicidade de design se sustenta tecnicamente. Para que a resposta seja confiável e personalizada, o back-end precisa:

- reconhecer a espécie a partir de uma imagem qualquer;
- conferir esse nome em bases botânicas reais;
- cruzar a espécie com dados de segurança (toxicidade para pets) e de uso fitoterápico;
- considerar o clima do lugar onde a pessoa está;
- mostrar **de onde veio cada informação**, sem apresentar palpite como fato.

O resultado desta fase é que a jornada do protótipo funciona de ponta a ponta. Uma foto gera uma resposta com cinco blocos de informação, cada um com sua origem identificada.

## 2. Visão geral da arquitetura

| Camada | Tecnologia | Papel |
| --- | --- | --- |
| Front-end | Preact + TypeScript + Vite (`frontend/`) | Envio da foto (URL, galeria ou câmera), localização e exibição do resultado em abas |
| Back-end | Java 21 + Spring Boot 4 (`backend/`) | Orquestra a análise, aplica as regras e expõe `POST /api/plantas/analisar` |
| IA | Spring AI + OpenAI (GPT-4o com visão) | Identificação da espécie pela foto e perfil de cuidados |
| Banco | PostgreSQL | Plantas, identificações, clima em cache, bases de referência |
| APIs externas | OpenWeather, GBIF, iNaturalist | Clima atual; confirmação do nome científico e links de referência |
| Fontes curadas | ASPCA; Formulário de Fitoterápicos da Anvisa | Toxicidade para cães e gatos; uso fitoterápico |

## 3. Fluxo de uma análise

```mermaid
sequenceDiagram
    participant U as Pessoa (front-end)
    participant B as Back-end
    participant IA as OpenAI (visão)
    participant G as GBIF / iNaturalist
    participant DB as PostgreSQL
    participant W as OpenWeather

    U->>B: foto + localização
    B->>IA: identificar a planta na imagem
    IA-->>B: nome científico, gênero, espécie, saúde, confiança
    B->>DB: toxicidade_planta (base ASPCA)
    B->>DB: planta já conhecida? (senão cria e gera cuidados)
    B->>G: confirmar nome e buscar links (1x por espécie)
    B->>DB: uso_fitoterapico (base Anvisa)
    B->>W: clima atual (cache de 30 min)
    B-->>U: Sobre, Cuidados, Clima, Toxicidade, Fitoterápico + fontes
```

## 4. Etapas de desenvolvimento

### Etapa 1: identificação pela foto
- **O que faz:** recebe a imagem (URL pública ou base64), valida o arquivo e envia ao modelo de visão com uma resposta estruturada (`PlantIdentificationResult`).
- **Decisões:**
  - temperatura baixa (0,2) e campo `confidence` honesto, com valores baixos quando a foto é ambígua;
  - se a foto não mostra uma planta, a resposta é um erro claro (`PlantNotIdentifiedException`, HTTP 422) em vez de um nome inventado;
  - o download de imagens bloqueia endereços internos ou privados (proteção contra SSRF) em `PlantImageLoader`.
- **Limitação:** o passo "foto → nome" é uma inferência da IA. Não existe fonte para ele, só para **conferir** o resultado (Etapa 5).

### Etapa 2: cuidados e clima
- **Cuidados:** perfil por espécie (luz, rega, umidade, temperatura, solo), gerado uma vez e guardado na tabela `cuidados_planta`.
- **Clima:** OpenWeather pela localização da pessoa, com cache de 30 minutos.
- **Recomendações:** regras em Java (`RegraRega`, `RegraTemperatura`, `RegraUmidade`, `RegraUV`, `RegraVento`) comparam o ideal da espécie com o clima atual e geram alertas NORMAL, ATENÇÃO ou CRÍTICO. As regras são código testável, não IA.

### Etapa 3: toxicidade para cães e gatos
- **Fonte:** base curada com 54 plantas comuns em casa, a partir da lista da **ASPCA Animal Poison Control** (tabela `toxicidade_planta`).
- **Como decide (`ToxicidadeService`):**
  1. busca a espécie exata na base;
  2. se não acha, busca o gênero inteiro, quando a ASPCA classifica o gênero todo (ex.: *Philodendron*);
  3. só então usa a estimativa da IA, marcada como **não verificada**.
- **Regra de segurança:** uma estimativa da IA nunca resulta em "segura". Uma planta só é "segura" se a base diz não tóxica **e** a identificação tem confiança de pelo menos 60%.
- **Na tela:** um selo no topo (Tóxica para pets, Atenção ou Segura), primeiros socorros e o link da fonte.

### Etapa 4: fontes clicáveis
Cada bloco da resposta traz a sua origem (`FonteDTO`: nome + link), e o front exibe esses links. Quando a informação é uma estimativa, o texto diz isso.

### Etapa 5: referências botânicas (aba Sobre)
- O nome científico dado pela IA é conferido no **GBIF** (backbone taxonômico mundial). O resultado só é aceito com 90% ou mais de confiança.
- A aba Sobre mostra links para comparar a espécie:
  - **iNaturalist:** fotos de observações reais;
  - **POWO:** Royal Botanic Gardens, Kew;
  - **GBIF:** classificação e ocorrências.
- As APIs são consultadas uma vez por espécie e o resultado fica guardado na tabela `plantas`. Se estiverem fora do ar, a análise continua normalmente.

### Etapa 6: uso fitoterápico
- **Fonte:** *Formulário de Fitoterápicos da Farmacopeia Brasileira*, 3ª edição (Anvisa, 2026). Ele foi baixado para `fontes/` e as monografias foram extraídas para a tabela `uso_fitoterapico`, que tem 20 plantas comuns em casa (camomila, hortelã, babosa, boldo etc.).
- **Conteúdo:** sintomas que ajuda a aliviar, principais efeitos, contraindicações, formas de preparo e o link para a monografia, onde estão as doses e o modo de usar.
- **Regra:** aqui **não há fallback para IA**. Se a espécie não está na base, o app diz que não há registro em fonte oficial. A aba sempre exibe "não substitui orientação médica".

## 5. Princípios que guiaram as decisões

1. **Fato com fonte, estimativa com aviso.** O que vem de base curada mostra a fonte. O que vem da IA é rotulado como tal.
2. **Na dúvida, o app protege.** Toxicidade incerta vira "Atenção", nunca "Segura". Uso medicinal sem fonte não é exibido.
3. **Regras em código, não em prompt.** Segurança e recomendações climáticas são classes Java com testes unitários.
4. **Falhas externas não derrubam a análise.** Se o clima, o GBIF ou o iNaturalist falharem, a resposta sai com o que estiver disponível.

## 6. Como rodar

1. **Pré-requisitos:** JDK 21 (o JDK 27 da extensão do VS Code não funciona com o Lombok do projeto), PostgreSQL com o banco `florahub` e Node.js.
2. **Variáveis de ambiente:** `DB_USERNAME`, `DB_PASSWORD`, `OPENAI_API_KEY`, `OPENWEATHER_API_KEY`.
3. **Back-end:**
   ```
   cd backend
   mvn spring-boot:run
   ```
4. **Front-end:**
   ```
   cd frontend
   npm install
   npm run dev
   ```
5. **Banco:** nesta fase não há migrations. O Hibernate cria e atualiza as tabelas (`ddl-auto=update`) e o `data.sql` carrega as bases de referência a cada inicialização, sem duplicar linhas.
6. **Testes:**
   ```
   cd backend
   mvn test
   ```
   São testes unitários de toxicidade, uso fitoterápico, referências botânicas e regras de recomendação.

## 7. Limitações conhecidas

- **Identificação:** depende da qualidade da foto e do modelo. A confiança aparece na tela para a pessoa avaliar.
- **Cuidados:** o perfil de cuidados ainda é gerado pela IA, sem fonte. O próximo passo é ancorá-lo em fontes.
- **Links da ASPCA:** apontam para a lista geral, não para a página de cada planta.
- **Cobertura das bases:** 54 plantas na toxicidade e 20 no uso fitoterápico, de um total de 85 monografias no Formulário.
- **Banco sem migrations:** facilita a fase de teste, mas antes de qualquer deploy o projeto deve voltar a ter migrations versionadas.

## 8. Próximos passos

- Ancorar os cuidados em fontes, buscando o texto antes de gerar a resposta (o mesmo padrão das Etapas 3 e 6).
- Diagnóstico por sintomas visuais (folha amarelada, pontas queimadas → causa provável), com base curada e fontes de extensão rural.
- Produtos de tratamento seguros para pets e crianças, priorizando soluções sem produtos tóxicos.
- RAG sobre fontes confiáveis (Formulário, guias técnicos), com o conhecimento empírico dos usuários guardado separado do conteúdo com fonte.
- Completar a base de uso fitoterápico com as 85 monografias e trocar os links da ASPCA pelos de cada planta.

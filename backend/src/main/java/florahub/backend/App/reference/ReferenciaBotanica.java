package florahub.backend.App.reference;

/**
 * Dados taxonômicos confirmados em bases botânicas externas.
 * gbifKey/nomeAceito/familia/statusTaxonomico vêm do GBIF; inaturalistTaxonId vem do iNaturalist.
 * Qualquer campo pode ser null quando a base não reconheceu o nome ou estava indisponível.
 */
public record ReferenciaBotanica(
        Long gbifKey,
        String nomeAceito,
        String familia,
        String statusTaxonomico,
        Long inaturalistTaxonId
) {

    public static final ReferenciaBotanica VAZIA = new ReferenciaBotanica(null, null, null, null, null);
}

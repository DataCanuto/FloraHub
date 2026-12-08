# Fontes de referência

Documentos usados para montar as bases de dados do FloraHub. Os PDFs ficam fora do git (`fontes/*.pdf` no `.gitignore`) por causa do tamanho. Baixe pelo link oficial e salve nesta pasta.

| Arquivo | Fonte | Usado em |
| --- | --- | --- |
| `FFFB-3a-edicao-2026-Anvisa.pdf` | Formulário de Fitoterápicos da Farmacopeia Brasileira, 3ª edição. Anvisa, 2026 (RDC nº 1.024, de 14/05/2026). [Página oficial](https://bibliotecadigital.anvisa.gov.br/jspui/handle/anvisa/21045) | Tabela `uso_fitoterapico` (`backend/src/main/resources/data.sql`) |
| (online) | [ASPCA Animal Poison Control: lista de plantas tóxicas e não tóxicas](https://www.aspca.org/pet-care/animal-poison-control/toxic-and-non-toxic-plants) | Tabela `toxicidade_planta` (`data.sql`) |
| (API) | [GBIF](https://www.gbif.org/), [iNaturalist](https://www.inaturalist.org/) e [POWO / Kew](https://powo.science.kew.org/) | Links de referência da aba Sobre (`ReferenciaBotanicaService`) |

A Anvisa permite reproduzir o Formulário desde que a fonte seja citada e o uso não seja comercial.

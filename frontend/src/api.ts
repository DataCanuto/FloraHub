export interface IdentificacaoDTO {
  nomePopular: string | null
  nomeCientifico: string | null
  genero: string | null
  especie: string | null
  aparenciaSaudavel: boolean | null
  recomendacaoTratamento: string | null
  confianca: number | null
  referencias: FonteDTO[]
}

export interface CuidadosDTO {
  luminosidadeIdeal: string | null
  rega: string | null
  frequenciaRega: string | null
  umidadeMin: number | null
  umidadeMax: number | null
  temperaturaMin: number | null
  temperaturaMax: number | null
  tipoSolo: string | null
  drenagem: string | null
  observacoes: string | null
}

export interface AmbienteDTO {
  temperatura: number | null
  umidade: number | null
  chuva: boolean | null
  velocidadeVento: number | null
  indiceUV: number | null
  descricaoClima: string | null
}

export type NivelRecomendacao = 'NORMAL' | 'ATENCAO' | 'CRITICO'

export interface RecomendacaoDTO {
  categoria: string
  nivel: NivelRecomendacao
  mensagem: string
}

export interface FonteDTO {
  nome: string | null
  url: string | null
}

export type NivelToxicidade = 'TOXICA' | 'NAO_TOXICA' | 'DESCONHECIDA'
export type NivelAlerta = 'PERIGO' | 'ATENCAO' | 'SEGURA'

export interface ContatoEmergencia {
  nome: string
  telefone: string | null
  quando: string
}

export interface AuxilioRapido {
  titulo: string
  passos: string[]
  contatos: ContatoEmergencia[]
}

export interface ToxicidadeDTO {
  caes: NivelToxicidade | null
  gatos: NivelToxicidade | null
  nivelAlerta: NivelAlerta | null
  mensagem: string | null
  principiosToxicos: string | null
  sintomas: string | null
  verificado: boolean
  fonte: FonteDTO | null
  auxilioRapido: AuxilioRapido | null
}

export interface UsoFitoterapicoDTO {
  encontrado: boolean
  partesUsadas: string | null
  sintomas: string | null
  efeitos: string | null
  contraindicacoes: string | null
  preparos: string[]
  aviso: string
  fonte: FonteDTO | null
}

export interface AnaliseResposta {
  analiseId: number
  identificacao: IdentificacaoDTO
  cuidados: CuidadosDTO | null
  toxicidade: ToxicidadeDTO | null
  usoFitoterapico: UsoFitoterapicoDTO | null
  ambiente: AmbienteDTO | null
  recomendacoes: RecomendacaoDTO[]
  status: NivelRecomendacao | null
  aviso: string | null
}

export interface AnalisarPlantaPayload {
  imageUrl: string
  latitude?: number
  longitude?: number
}

export async function analisarPlanta(payload: AnalisarPlantaPayload): Promise<AnaliseResposta> {
  const response = await fetch('/api/plantas/analisar', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })

  if (!response.ok) {
    const body = await response.json().catch(() => null)
    const message = body?.error ?? `Falha ao analisar a planta (HTTP ${response.status}).`
    throw new Error(message)
  }

  return response.json()
}

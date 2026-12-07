import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import Button from '../components/Button'
import Eyebrow from '../components/Eyebrow'
import Layout from '../components/Layout'
import PageHeader from '../components/PageHeader'
import { useAuth } from '../contexts/AuthContext'
import { useConteudo } from '../contexts/ConteudoContext'
import { useToast } from '../contexts/ToastContext'
import {
  apoiadores as apoiadoresPadrao,
  docs as docsPadrao,
  parceiros as parceirosPadrao,
  titulosPaginas as titulosPaginasPadrao,
} from '../data/siteData'
import {
  baixarDocumento,
  enviarDocumento,
  excluirDocumento,
  listarDocumentos,
} from '../services/documentos'

const LIMITE_BYTES = 20 * 1024 * 1024
const EXTENSOES_PERMITIDAS = ['.pdf', '.doc', '.docx']

function formatarTamanho(bytes) {
  if (!bytes && bytes !== 0) return ''
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

function normalizarChave(texto) {
  return String(texto || '').trim().toLowerCase()
}

export default function Transparencia() {
  const cab = useConteudo('titulosPaginas', titulosPaginasPadrao).transparencia
  const docs = useConteudo('docs', docsPadrao)
  const apoiadores = useConteudo('apoiadores', apoiadoresPadrao)
  const parceiros = useConteudo('parceiros', parceirosPadrao)
  const { ehAdmin } = useAuth()
  const { mostrarToast } = useToast()

  const [documentosEnviados, setDocumentosEnviados] = useState([])
  const [ocupadoChave, setOcupadoChave] = useState(null)
  const [tituloExtra, setTituloExtra] = useState('')
  const inputSlotRef = useRef(null)
  const slotSelecionadoRef = useRef({ titulo: '', docAnteriorId: null })
  const inputExtraRef = useRef(null)

  const carregarDocumentos = useCallback(async () => {
    try {
      const lista = await listarDocumentos()
      setDocumentosEnviados(Array.isArray(lista) ? lista : [])
    } catch {
      // mantém os itens padrão em estado "Em breve" se a API falhar
    }
  }, [])

  useEffect(() => {
    carregarDocumentos()
  }, [carregarDocumentos])

  const { itensPreset, documentosExtras } = useMemo(() => {
    const porTitulo = new Map()
    documentosEnviados.forEach((doc) => {
      const chave = normalizarChave(doc.titulo)
      if (chave && !porTitulo.has(chave)) {
        porTitulo.set(chave, doc)
      }
    })

    const chavesPreset = new Set()
    const preset = docs.map((item) => {
      const chave = normalizarChave(item.name)
      chavesPreset.add(chave)
      return {
        chave: item.name,
        titulo: item.name,
        arquivo: porTitulo.get(chave) ?? null,
      }
    })

    const extras = documentosEnviados.filter((doc) => {
      const chave = normalizarChave(doc.titulo)
      return !chave || !chavesPreset.has(chave)
    })

    return { itensPreset: preset, documentosExtras: extras }
  }, [docs, documentosEnviados])

  function validarArquivo(arquivo) {
    const nome = arquivo.name.toLowerCase()
    if (!EXTENSOES_PERMITIDAS.some((ext) => nome.endsWith(ext))) {
      mostrarToast({ tipo: 'erro', mensagem: 'Envie apenas arquivos PDF, DOC ou DOCX.' })
      return false
    }
    if (arquivo.size > LIMITE_BYTES) {
      mostrarToast({ tipo: 'erro', mensagem: 'O arquivo excede o tamanho máximo de 20 MB.' })
      return false
    }
    return true
  }

  function abrirSeletorParaSlot(titulo, docAnteriorId) {
    slotSelecionadoRef.current = { titulo, docAnteriorId }
    inputSlotRef.current?.click()
  }

  async function aoEnviarParaSlot(e) {
    const arquivo = e.target.files?.[0]
    e.target.value = ''
    if (!arquivo || !validarArquivo(arquivo)) return

    const { titulo, docAnteriorId } = slotSelecionadoRef.current
    setOcupadoChave(titulo)
    try {
      await enviarDocumento(arquivo, titulo)
      if (docAnteriorId) {
        await excluirDocumento(docAnteriorId).catch(() => {})
      }
      mostrarToast({ tipo: 'sucesso', mensagem: `"${titulo}" atualizado com sucesso.` })
      await carregarDocumentos()
    } catch (erro) {
      if (erro.status !== 429) mostrarToast({ tipo: 'erro', mensagem: erro.message })
    } finally {
      setOcupadoChave(null)
    }
  }

  async function aoEnviarExtra(e) {
    const arquivo = e.target.files?.[0]
    e.target.value = ''
    if (!arquivo || !validarArquivo(arquivo)) return

    const tituloFinal = tituloExtra.trim() || arquivo.name.replace(/\.[^.]+$/, '')
    setOcupadoChave('__extra__')
    try {
      await enviarDocumento(arquivo, tituloFinal)
      setTituloExtra('')
      mostrarToast({ tipo: 'sucesso', mensagem: `"${tituloFinal}" enviado para Transparência.` })
      await carregarDocumentos()
    } catch (erro) {
      if (erro.status !== 429) mostrarToast({ tipo: 'erro', mensagem: erro.message })
    } finally {
      setOcupadoChave(null)
    }
  }

  async function handleBaixar(doc) {
    setOcupadoChave(doc.id)
    try {
      await baixarDocumento(doc.id, doc.nomeOriginal)
    } catch (erro) {
      mostrarToast({ tipo: 'erro', mensagem: erro.message })
    } finally {
      setOcupadoChave(null)
    }
  }

  async function handleExcluir(doc, chaveLoading) {
    setOcupadoChave(chaveLoading)
    try {
      await excluirDocumento(doc.id)
      mostrarToast({ tipo: 'sucesso', mensagem: 'Documento removido.' })
      await carregarDocumentos()
    } catch (erro) {
      if (erro.status !== 429) mostrarToast({ tipo: 'erro', mensagem: erro.message })
    } finally {
      setOcupadoChave(null)
    }
  }

  const totalLinhas = itensPreset.length + documentosExtras.length

  return (
    <Layout>
      <PageHeader
        eyebrow={cab.eyebrow}
        title={cab.titulo}
        lead={cab.lead}
        imagemFundo={cab.imagem}
      />

      <section className="px-6 md:px-10 py-16 bg-white">
        <div className="max-w-content mx-auto">
          <Eyebrow>Documentos institucionais</Eyebrow>
          <h2 className="font-display font-bold text-[28px] text-navy mb-6">Governança</h2>

          {ehAdmin && (
            <input
              ref={inputSlotRef}
              type="file"
              accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
              className="hidden"
              onChange={aoEnviarParaSlot}
            />
          )}

          <div className="border border-border rounded-lg2 overflow-hidden">
            {itensPreset.map((item, i) => {
              const doc = item.arquivo
              const ocupado = ocupadoChave === item.chave || (doc && ocupadoChave === doc.id)
              const temProximaLinha = i < totalLinhas - 1

              return (
                <div
                  key={item.chave}
                  className={`docrow flex flex-wrap items-center justify-between gap-4 px-6 py-4 ${
                    temProximaLinha ? 'border-b border-border-hairline' : ''
                  }`}
                >
                  <div className="flex items-center gap-3 min-w-[220px] flex-1">
                    <i
                      className={`ph ${doc ? 'ph-file-arrow-down text-teal-accessible' : 'ph-file-text text-ink-caption'} text-[20px] shrink-0`}
                    />
                    <div>
                      <span className="text-[15px] text-ink block">{item.titulo}</span>
                      {doc && (
                        <span className="text-[12px] text-ink-caption block mt-0.5">
                          {doc.nomeOriginal} · {formatarTamanho(doc.tamanho)}
                        </span>
                      )}
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-4">
                    <span
                      className={`font-label text-[11px] tracking-[0.1em] uppercase ${
                        doc ? 'text-teal-accessible' : 'text-ink-caption'
                      }`}
                    >
                      {doc ? 'Disponível' : 'Em breve'}
                    </span>

                    {doc && (
                      <button
                        type="button"
                        onClick={() => handleBaixar(doc)}
                        disabled={ocupado}
                        className="font-label font-bold text-[11px] tracking-[0.08em] uppercase text-teal-accessible cursor-pointer disabled:opacity-50"
                      >
                        Baixar
                      </button>
                    )}

                    {ehAdmin && (
                      <>
                        <button
                          type="button"
                          onClick={() => abrirSeletorParaSlot(item.titulo, doc?.id ?? null)}
                          disabled={ocupado}
                          className="font-label font-bold text-[11px] tracking-[0.08em] uppercase text-navy cursor-pointer disabled:opacity-50"
                        >
                          {ocupadoChave === item.chave ? 'Enviando...' : doc ? 'Substituir' : 'Enviar arquivo'}
                        </button>
                        {doc && (
                          <button
                            type="button"
                            onClick={() => handleExcluir(doc, item.chave)}
                            disabled={ocupado}
                            className="font-label text-[11px] tracking-[0.08em] uppercase text-danger cursor-pointer disabled:opacity-50"
                          >
                            Excluir
                          </button>
                        )}
                      </>
                    )}
                  </div>
                </div>
              )
            })}

            {documentosExtras.map((doc, i) => {
              const ocupado = ocupadoChave === doc.id
              const temProximaLinha = itensPreset.length + i < totalLinhas - 1
              return (
                <div
                  key={doc.id}
                  className={`docrow flex flex-wrap items-center justify-between gap-4 px-6 py-4 ${
                    temProximaLinha ? 'border-b border-border-hairline' : ''
                  }`}
                >
                  <div className="flex items-center gap-3 min-w-[220px] flex-1">
                    <i className="ph ph-file-arrow-down text-teal-accessible text-[20px] shrink-0" />
                    <div>
                      <span className="text-[15px] text-ink block">{doc.titulo || doc.nomeOriginal}</span>
                      <span className="text-[12px] text-ink-caption block mt-0.5">
                        {doc.nomeOriginal} · {formatarTamanho(doc.tamanho)}
                      </span>
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-4">
                    <span className="font-label text-[11px] tracking-[0.1em] uppercase text-teal-accessible">
                      Disponível
                    </span>
                    <button
                      type="button"
                      onClick={() => handleBaixar(doc)}
                      disabled={ocupado}
                      className="font-label font-bold text-[11px] tracking-[0.08em] uppercase text-teal-accessible cursor-pointer disabled:opacity-50"
                    >
                      Baixar
                    </button>
                    {ehAdmin && (
                      <button
                        type="button"
                        onClick={() => handleExcluir(doc, doc.id)}
                        disabled={ocupado}
                        className="font-label text-[11px] tracking-[0.08em] uppercase text-danger cursor-pointer disabled:opacity-50"
                      >
                        Excluir
                      </button>
                    )}
                  </div>
                </div>
              )
            })}
          </div>

          {ehAdmin && (
            <div className="mt-6 bg-cream border border-border rounded-lg2 p-5 flex flex-col md:flex-row md:items-end gap-4">
              <label className="flex-1 block">
                <span className="font-label text-[10px] tracking-[0.1em] uppercase text-ink-caption block">
                  Adicionar outro documento público (opcional)
                </span>
                <input
                  type="text"
                  value={tituloExtra}
                  onChange={(e) => setTituloExtra(e.target.value)}
                  placeholder="Ex.: Relatório de atividades 2026"
                  className="w-full mt-1.5 border border-input-border bg-white rounded-md2 px-3 py-2.5 text-sm focus:border-teal-accessible focus:outline-none"
                />
              </label>
              <div>
                <input
                  ref={inputExtraRef}
                  type="file"
                  accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                  className="hidden"
                  onChange={aoEnviarExtra}
                  disabled={ocupadoChave === '__extra__'}
                />
                <Button
                  variant="amber"
                  icon="ph-upload-simple"
                  type="button"
                  disabled={ocupadoChave === '__extra__'}
                  onClick={() => inputExtraRef.current?.click()}
                  className="disabled:opacity-60 disabled:cursor-not-allowed"
                >
                  {ocupadoChave === '__extra__' ? 'Enviando...' : 'Enviar PDF / DOC'}
                </Button>
              </div>
            </div>
          )}
        </div>
      </section>

      <section className="px-6 md:px-10 py-16 bg-cream border-y border-border-warm">
        <div className="max-w-content mx-auto">
          <Eyebrow>Quem apoia</Eyebrow>
          <h2 className="font-display font-bold text-[28px] text-navy mb-6">Apoiadores institucionais</h2>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4 mb-12">
            {apoiadores.map((a) => (
              <div
                key={a.name}
                title={a.name}
                className="bg-white border border-border rounded-md2 h-20 flex items-center justify-center text-center px-3 text-[12px] text-ink-soft font-label"
              >
                {a.logo ? (
                  <img src={a.logo} alt={a.name} className="max-h-12 max-w-full object-contain" loading="lazy" />
                ) : (
                  a.name
                )}
              </div>
            ))}
          </div>

          <Eyebrow>Quem colabora</Eyebrow>
          <h2 className="font-display font-bold text-[28px] text-navy mb-6">Parceiros</h2>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">
            {parceiros.map((p) => (
              <div
                key={p.name}
                title={p.name}
                className="bg-white border border-border rounded-md2 h-20 flex items-center justify-center text-center px-3 text-[12px] text-ink-soft font-label"
              >
                {p.logo ? (
                  <img src={p.logo} alt={p.name} className="max-h-12 max-w-full object-contain" loading="lazy" />
                ) : (
                  p.name
                )}
              </div>
            ))}
          </div>
        </div>
      </section>
    </Layout>
  )
}

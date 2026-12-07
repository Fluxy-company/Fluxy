import { useCallback, useEffect, useMemo, useState } from 'react'
import Button from '../../components/Button'
import Layout from '../../components/Layout'
import PageHeader from '../../components/PageHeader'
import EmptyState from '../../components/ui/EmptyState'
import Skeleton from '../../components/ui/Skeleton'
import Tabs from '../../components/ui/Tabs'
import { CampoImagem, SeletorCor, SeletorIcone } from '../../components/painel/SeletoresVisuais'
import { useRecarregarConteudo } from '../../contexts/ConteudoContext'
import { useToast } from '../../contexts/ToastContext'
import { ABAS_PAINEL_SITE, DESTINOS_SITE } from '../../data/painelSiteSchema'
import * as dadosPadrao from '../../data/siteData'
import {
  descartarRascunho,
  listarConteudosParaEdicao,
  listarVersoes,
  publicarConteudo,
  restaurarVersao,
  salvarRascunho,
} from '../../services/conteudo'

const INPUT_CLS =
  'w-full mt-1.5 border border-input-border bg-surface-input rounded-md2 px-3 py-2.5 text-sm focus:border-teal-accessible focus:outline-none'
const LABEL_CLS = 'font-label text-[10px] tracking-[0.1em] uppercase text-ink-caption'

function clonar(valor) {
  return JSON.parse(JSON.stringify(valor ?? null))
}

function modeloVazio(modelo) {
  if (Array.isArray(modelo)) return []
  if (modelo && typeof modelo === 'object') {
    return Object.fromEntries(Object.entries(modelo).map(([k, v]) => [k, modeloVazio(v)]))
  }
  if (typeof modelo === 'number') return 0
  if (typeof modelo === 'boolean') return false
  return ''
}

function mesclarObjeto(padrao, salvo) {
  if (!padrao || typeof padrao !== 'object' || Array.isArray(padrao)) return salvo ?? padrao
  if (!salvo || typeof salvo !== 'object' || Array.isArray(salvo)) return clonar(padrao)
  const resultado = clonar(padrao)
  Object.keys(salvo).forEach((k) => {
    if (padrao[k] && typeof padrao[k] === 'object' && !Array.isArray(padrao[k])) {
      resultado[k] = mesclarObjeto(padrao[k], salvo[k])
    } else {
      resultado[k] = salvo[k]
    }
  })
  return resultado
}

function construirValoresIniciais(registros) {
  const mapaRegistros = Object.fromEntries((registros ?? []).map((r) => [r.chave, r]))
  const chaves = new Set([
    ...ABAS_PAINEL_SITE.flatMap((aba) => aba.blocos.map((b) => b.chave)),
  ])
  const resultado = {}

  chaves.forEach((chave) => {
    const padrao = dadosPadrao[chave]
    const reg = mapaRegistros[chave]
    const fonte = reg?.valorRascunho ?? reg?.valorPublicado
    let atual = padrao
    if (fonte) {
      try {
        const parsed = JSON.parse(fonte)
        atual = Array.isArray(padrao) ? parsed : mesclarObjeto(padrao, parsed)
      } catch {
        atual = padrao
      }
    }
    resultado[chave] = clonar(atual)
  })

  return resultado
}

function formatarData(iso) {
  return iso ? new Date(iso).toLocaleString('pt-BR') : ''
}

function CampoFormulario({ campo, valor, onChange }) {
  if (campo.tipo === 'imagem') {
    return (
      <CampoImagem
        rotulo={campo.label}
        valor={valor}
        onChange={onChange}
        ajuda={campo.ajuda}
        fundoEscuro={campo.fundoEscuro}
        dicaLogo={campo.dicaLogo}
      />
    )
  }

  if (campo.tipo === 'cor') {
    return <SeletorCor rotulo={campo.label} valor={valor} onChange={onChange} />
  }

  if (campo.tipo === 'icone') {
    return <SeletorIcone rotulo={campo.label} valor={valor} onChange={onChange} />
  }

  if (campo.tipo === 'booleano') {
    return (
      <label className="flex items-center gap-2.5 pt-1 cursor-pointer">
        <input
          type="checkbox"
          checked={Boolean(valor)}
          onChange={(e) => onChange(e.target.checked)}
        />
        <span className="text-[13px] text-ink-soft">{campo.label}</span>
      </label>
    )
  }

  if (campo.tipo === 'numero') {
    return (
      <label className="block">
        <span className={LABEL_CLS}>{campo.label}</span>
        <input
          type="number"
          value={valor ?? 0}
          onChange={(e) => onChange(Number(e.target.value))}
          className={INPUT_CLS}
        />
      </label>
    )
  }

  if (campo.tipo === 'select') {
    return (
      <label className="block">
        <span className={LABEL_CLS}>{campo.label}</span>
        <select value={valor ?? ''} onChange={(e) => onChange(e.target.value)} className={INPUT_CLS}>
          {campo.opcoes.map((op) => (
            <option key={op} value={op}>
              {op}
            </option>
          ))}
        </select>
      </label>
    )
  }

  if (campo.tipo === 'destino') {
    const conhecido = DESTINOS_SITE.some((d) => d.valor === valor)
    return (
      <label className="block">
        <span className={LABEL_CLS}>{campo.label}</span>
        <select value={valor ?? '/'} onChange={(e) => onChange(e.target.value)} className={INPUT_CLS}>
          {!conhecido && valor && <option value={valor}>{valor}</option>}
          {DESTINOS_SITE.map((d) => (
            <option key={d.valor} value={d.valor}>
              {d.nome}
            </option>
          ))}
        </select>
      </label>
    )
  }

  if (campo.tipo === 'textoLongo') {
    return (
      <label className="block">
        <span className={LABEL_CLS}>{campo.label}</span>
        <textarea
          rows={3}
          value={valor ?? ''}
          onChange={(e) => onChange(e.target.value)}
          className={INPUT_CLS}
        />
      </label>
    )
  }

  return (
    <label className="block">
      <span className={LABEL_CLS}>{campo.label}</span>
      <input
        type="text"
        value={valor ?? ''}
        onChange={(e) => onChange(e.target.value)}
        className={INPUT_CLS}
      />
    </label>
  )
}

function EditorCampos({ campos, valor, onChange }) {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
      {campos.map((campo) => (
        <div key={campo.nome} className={campo.larguraTotal ? 'sm:col-span-2' : ''}>
          <CampoFormulario
            campo={campo}
            valor={valor?.[campo.nome]}
            onChange={(novo) => onChange({ ...(valor ?? {}), [campo.nome]: novo })}
          />
        </div>
      ))}
    </div>
  )
}

function EditorLista({ bloco, lista, onChange }) {
  const padraoBase = dadosPadrao[bloco.chave]?.[0]
  const itens = Array.isArray(lista) ? lista : []

  function adicionarItem() {
    const novoBase = padraoBase ? modeloVazio(padraoBase) : {}
    bloco.campos.forEach((c) => {
      if (novoBase[c.nome] === undefined) {
        if (c.tipo === 'numero') novoBase[c.nome] = 0
        else if (c.tipo === 'booleano') novoBase[c.nome] = false
        else if (c.tipo === 'select') novoBase[c.nome] = c.opcoes?.[0] ?? ''
        else if (c.tipo === 'destino') novoBase[c.nome] = DESTINOS_SITE[0].valor
        else if (c.tipo === 'cor') novoBase[c.nome] = 'var(--teal)'
        else if (c.tipo === 'icone') novoBase[c.nome] = 'ph-sparkle'
        else novoBase[c.nome] = ''
      }
    })
    const novo = bloco.normalizarNovo ? bloco.normalizarNovo(novoBase) : novoBase
    onChange([...itens, novo])
  }

  return (
    <div className="space-y-3">
      {itens.map((item, i) => (
        <div key={i} className="border border-border rounded-md2 p-4 space-y-4 bg-white">
          <div className="flex items-center justify-between gap-2 pb-2 border-b border-border-hairline">
            <span className="font-display font-medium text-[14px] text-navy">
              {bloco.tituloItem ? bloco.tituloItem(item, i) : `Item ${i + 1}`}
            </span>
            <button
              type="button"
              onClick={() => onChange(itens.filter((_, j) => j !== i))}
              className="font-label text-[11px] tracking-[0.08em] uppercase text-danger cursor-pointer"
            >
              Remover item
            </button>
          </div>
          <EditorCampos
            campos={bloco.campos}
            valor={item}
            onChange={(novo) => onChange(itens.map((v, j) => (j === i ? novo : v)))}
          />
        </div>
      ))}

      <Button variant="amber" icon="ph-plus" type="button" onClick={adicionarItem}>
        Adicionar item
      </Button>
    </div>
  )
}

export default function PainelSite() {
  const { mostrarToast } = useToast()
  const recarregarSite = useRecarregarConteudo()
  const [abaId, setAbaId] = useState(ABAS_PAINEL_SITE[0].id)
  const [registros, setRegistros] = useState(null)
  const [erro, setErro] = useState('')
  const [valores, setValores] = useState({})
  const [chavesAlteradas, setChavesAlteradas] = useState(() => new Set())
  const [abertos, setAbertos] = useState(() => ({ identidade: true, textosHome: true }))
  const [ocupado, setOcupado] = useState(false)
  const [historicoModal, setHistoricoModal] = useState(null)

  const abas = useMemo(
    () => ABAS_PAINEL_SITE.map((a) => ({ valor: a.id, titulo: a.titulo })),
    []
  )
  const abaAtual = useMemo(
    () => ABAS_PAINEL_SITE.find((a) => a.id === abaId) ?? ABAS_PAINEL_SITE[0],
    [abaId]
  )
  const registrosPorChave = useMemo(
    () => Object.fromEntries((registros ?? []).map((r) => [r.chave, r])),
    [registros]
  )
  const chavesDaAba = useMemo(
    () => [...new Set(abaAtual.blocos.map((b) => b.chave))],
    [abaAtual]
  )

  const carregar = useCallback(async () => {
    setErro('')
    try {
      const lista = await listarConteudosParaEdicao()
      setRegistros(lista)
      setValores(construirValoresIniciais(lista))
      setChavesAlteradas(new Set())
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  useEffect(() => {
    const primeiroBloco = abaAtual.blocos[0]?.id
    if (primeiroBloco) {
      setAbertos((prev) => (prev[primeiroBloco] === undefined ? { ...prev, [primeiroBloco]: true } : prev))
    }
  }, [abaAtual])

  function lerValorBloco(bloco) {
    const raiz = valores[bloco.chave]
    return bloco.subchave ? raiz?.[bloco.subchave] : raiz
  }

  function atualizarBloco(bloco, novoValor) {
    setValores((prev) => {
      const atual = prev[bloco.chave]
      const atualizado = bloco.subchave
        ? { ...(atual ?? {}), [bloco.subchave]: novoValor }
        : novoValor
      return { ...prev, [bloco.chave]: atualizado }
    })
    setChavesAlteradas((prev) => {
      const next = new Set(prev)
      next.add(bloco.chave)
      return next
    })
  }

  const temAlteracaoNaAba = chavesDaAba.some((c) => chavesAlteradas.has(c))
  const temRascunhoNaAba = chavesDaAba.some((c) => Boolean(registrosPorChave[c]?.valorRascunho))

  async function executar(acao, mensagem) {
    setOcupado(true)
    try {
      await acao()
      await carregar()
      if (mensagem) mostrarToast({ tipo: 'sucesso', mensagem })
    } catch (e) {
      if (e.status !== 429) mostrarToast({ tipo: 'erro', mensagem: e.message })
    } finally {
      setOcupado(false)
    }
  }

  function salvarAba() {
    const alvo = chavesDaAba.filter((c) => chavesAlteradas.has(c))
    if (alvo.length === 0) return
    executar(async () => {
      for (const chave of alvo) {
        await salvarRascunho(chave, valores[chave])
      }
    }, 'Rascunho salvo.')
  }

  function publicarAba() {
    const alteradas = chavesDaAba.filter((c) => chavesAlteradas.has(c))
    const paraPublicar = chavesDaAba.filter(
      (c) => chavesAlteradas.has(c) || Boolean(registrosPorChave[c]?.valorRascunho)
    )
    if (paraPublicar.length === 0) return
    executar(async () => {
      for (const chave of alteradas) {
        await salvarRascunho(chave, valores[chave])
      }
      for (const chave of paraPublicar) {
        await publicarConteudo(chave)
      }
      await recarregarSite(true)
    }, 'Alterações publicadas no site.')
  }

  function descartarAba() {
    const comRascunho = chavesDaAba.filter((c) => Boolean(registrosPorChave[c]?.valorRascunho))
    executar(async () => {
      for (const chave of comRascunho) {
        await descartarRascunho(chave)
      }
    }, 'Rascunhos descartados.')
  }

  async function abrirHistorico(bloco) {
    try {
      const versoes = await listarVersoes(bloco.chave)
      setHistoricoModal({ chave: bloco.chave, titulo: bloco.titulo, versoes })
    } catch (e) {
      if (e.status !== 429) mostrarToast({ tipo: 'erro', mensagem: e.message })
    }
  }

  function restaurar(chave, versaoId) {
    executar(async () => {
      await restaurarVersao(chave, versaoId)
      setHistoricoModal(null)
    }, 'Versão restaurada como rascunho. Clique em "Publicar no site" para aplicar.')
  }

  return (
    <Layout>
      <PageHeader
        eyebrow="Painel de gestão"
        title="Edição do site"
        lead="Atualize textos, cores, ícones e imagens de forma simples. As mudanças só vão ao ar quando você clicar em Publicar no site."
      />
      <section className="px-6 md:px-10 py-14">
        <div className="max-w-content mx-auto">
          <Tabs abas={abas} ativa={abaId} onChange={setAbaId} className="mb-8" />

          {!registros && !erro && <Skeleton className="h-40" />}

          {erro && (
            <EmptyState
              icone="ph-light ph-warning-circle"
              titulo="Não foi possível carregar o conteúdo"
              descricao={erro}
              acao={
                <button
                  type="button"
                  onClick={carregar}
                  className="font-label font-bold text-[13px] tracking-[0.08em] uppercase text-teal-accessible"
                >
                  Tentar novamente
                </button>
              }
            />
          )}

          {registros && (
            <div className="space-y-6">
              <div className="bg-white border border-border rounded-lg2 shadow-card p-5 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <h2 className="font-display font-medium text-navy text-[18px] m-0">{abaAtual.titulo}</h2>
                  <p className="text-[13px] text-ink-soft mt-1 m-0">
                    {temAlteracaoNaAba
                      ? 'Você tem alterações ainda não salvas nesta aba.'
                      : temRascunhoNaAba
                        ? 'Há um rascunho salvo aguardando publicação.'
                        : 'Tudo publicado no site.'}
                  </p>
                </div>
                <div className="flex flex-wrap items-center gap-3">
                  <Button
                    variant="outline"
                    icon="ph-floppy-disk"
                    type="button"
                    onClick={salvarAba}
                    disabled={ocupado || !temAlteracaoNaAba}
                    className="disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Salvar rascunho
                  </Button>
                  <Button
                    variant="amber"
                    icon="ph-check"
                    type="button"
                    onClick={publicarAba}
                    disabled={ocupado || (!temAlteracaoNaAba && !temRascunhoNaAba)}
                    className="disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Publicar no site
                  </Button>
                  {temRascunhoNaAba && (
                    <button
                      type="button"
                      onClick={descartarAba}
                      disabled={ocupado}
                      className="font-label text-[12px] tracking-[0.08em] uppercase text-danger cursor-pointer"
                    >
                      Descartar rascunhos
                    </button>
                  )}
                </div>
              </div>

              {abaAtual.blocos.map((bloco) => {
                const aberto = Boolean(abertos[bloco.id])
                const reg = registrosPorChave[bloco.chave]
                const alteradoBloco = chavesAlteradas.has(bloco.chave)
                const temRascunhoBloco = Boolean(reg?.valorRascunho)

                return (
                  <div key={bloco.id} className="bg-white border border-border rounded-lg2 shadow-card overflow-hidden">
                    <div className="px-6 py-4 flex flex-wrap items-center justify-between gap-3 bg-cream/40 border-b border-border-hairline">
                      <button
                        type="button"
                        onClick={() => setAbertos((prev) => ({ ...prev, [bloco.id]: !aberto }))}
                        className="flex-1 text-left flex items-center gap-3 cursor-pointer"
                      >
                        <i
                          className={`ph-light ${aberto ? 'ph-caret-down' : 'ph-caret-right'} text-[18px] text-teal-accessible`}
                        />
                        <div>
                          <div className="flex flex-wrap items-center gap-2">
                            <span className="font-display font-medium text-navy text-[16px]">{bloco.titulo}</span>
                            {alteradoBloco && (
                              <span className="font-label text-[10px] tracking-[0.08em] uppercase px-2 py-0.5 rounded bg-amber/20 text-navy">
                                Não salvo
                              </span>
                            )}
                            {!alteradoBloco && temRascunhoBloco && (
                              <span className="font-label text-[10px] tracking-[0.08em] uppercase px-2 py-0.5 rounded bg-teal-pale text-navy">
                                Rascunho
                              </span>
                            )}
                          </div>
                          <p className="text-[13px] text-ink-soft mt-0.5 mb-0">{bloco.descricao}</p>
                        </div>
                      </button>

                      <button
                        type="button"
                        onClick={() => abrirHistorico(bloco)}
                        className="font-label text-[11px] tracking-[0.08em] uppercase text-teal-accessible cursor-pointer shrink-0"
                      >
                        Histórico
                      </button>
                    </div>

                    {aberto && (
                      <div className="p-6 space-y-4">
                        {bloco.aviso && (
                          <div className="flex items-start gap-2.5 bg-teal-pale/40 border border-teal-accessible/30 rounded-md2 px-4 py-3 text-[13px] text-navy">
                            <i className="ph-light ph-info text-[18px] text-teal-accessible mt-0.5 shrink-0" />
                            <span>{bloco.aviso}</span>
                          </div>
                        )}

                        {bloco.tipo === 'lista' ? (
                          <EditorLista
                            bloco={bloco}
                            lista={lerValorBloco(bloco)}
                            onChange={(novo) => atualizarBloco(bloco, novo)}
                          />
                        ) : (
                          <EditorCampos
                            campos={bloco.campos}
                            valor={lerValorBloco(bloco)}
                            onChange={(novo) => atualizarBloco(bloco, novo)}
                          />
                        )}
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          )}
        </div>
      </section>

      {historicoModal && (
        <div
          className="fixed inset-0 z-[150] bg-navy/50 flex items-center justify-center p-4"
          onClick={() => setHistoricoModal(null)}
        >
          <div
            className="bg-white border border-border rounded-lg2 shadow-2xl max-w-[540px] w-full p-6 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between gap-3">
              <h3 className="font-display font-medium text-navy text-[18px] m-0">
                Histórico · {historicoModal.titulo}
              </h3>
              <button
                type="button"
                onClick={() => setHistoricoModal(null)}
                className="text-ink-caption hover:text-navy cursor-pointer"
                aria-label="Fechar histórico"
              >
                <i className="ph-light ph-x text-[20px]" />
              </button>
            </div>

            {historicoModal.versoes.length === 0 ? (
              <p className="text-[13px] text-ink-soft m-0">Nenhuma versão publicada ainda para esta seção.</p>
            ) : (
              <ul className="divide-y divide-border max-h-80 overflow-y-auto m-0 p-0 list-none">
                {historicoModal.versoes.map((v) => (
                  <li key={v.id} className="flex items-center justify-between gap-3 py-3">
                    <span className="text-[13px] text-ink-soft">
                      {formatarData(v.publicadoEm)} · {v.publicadoPor}
                    </span>
                    <button
                      type="button"
                      onClick={() => restaurar(historicoModal.chave, v.id)}
                      disabled={ocupado}
                      className="font-label text-[11px] tracking-[0.08em] uppercase text-teal-accessible cursor-pointer"
                    >
                      Restaurar
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      )}
    </Layout>
  )
}

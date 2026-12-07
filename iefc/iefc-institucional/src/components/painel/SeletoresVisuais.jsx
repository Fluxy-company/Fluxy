import { useState } from 'react'
import { useToast } from '../../contexts/ToastContext'
import { ICONES_IEFC, PALETA_CORES_IEFC, resolverHexCor } from '../../data/painelSiteSchema'
import { enviarImagem } from '../../services/conteudo'

const LABEL_CLS = 'font-label text-[10px] tracking-[0.1em] uppercase text-ink-caption block'

export function CampoImagem({ valor, onChange, rotulo, ajuda, fundoEscuro = false, dicaLogo = false }) {
  const { mostrarToast } = useToast()
  const [enviando, setEnviando] = useState(false)

  async function escolher(e) {
    const arquivo = e.target.files?.[0]
    e.target.value = ''
    if (!arquivo) return
    setEnviando(true)
    try {
      const { url } = await enviarImagem(arquivo)
      onChange(url)
      mostrarToast({ tipo: 'sucesso', mensagem: 'Imagem enviada. Clique em Salvar ou Publicar para aplicar.' })
    } catch (erro) {
      if (erro.status !== 429) mostrarToast({ tipo: 'erro', mensagem: erro.message })
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div>
      <span className={LABEL_CLS}>{rotulo}</span>
      {ajuda && <p className="text-[12px] text-ink-caption mt-1 mb-0">{ajuda}</p>}
      <div className="flex flex-wrap items-center gap-4 mt-2">
        <div
          className={`w-24 h-20 rounded-md2 border flex items-center justify-center overflow-hidden p-1.5 ${
            fundoEscuro ? 'bg-navy border-navy' : 'bg-surface-input border-border'
          }`}
        >
          {valor ? (
            <img src={valor} alt={rotulo} className="max-w-full max-h-full object-contain rounded" />
          ) : (
            <span className={`text-[11px] text-center ${fundoEscuro ? 'text-white/60' : 'text-ink-caption'}`}>
              Sem imagem
            </span>
          )}
        </div>

        <div className="space-y-1.5">
          <div className="flex flex-wrap items-center gap-3">
            <label className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-md2 bg-teal-accessible text-white font-label font-bold text-[11px] tracking-[0.08em] uppercase cursor-pointer hover:opacity-90 transition-opacity">
              <i className="ph-light ph-upload-simple text-[15px]" />
              {enviando ? 'Enviando...' : valor ? 'Trocar imagem' : 'Enviar imagem'}
              <input
                type="file"
                accept="image/jpeg,image/png,image/gif,image/webp"
                className="hidden"
                onChange={escolher}
                disabled={enviando}
              />
            </label>
            {valor && (
              <button
                type="button"
                onClick={() => onChange('')}
                className="px-3 py-2 rounded-md2 border border-danger/30 font-label text-[11px] tracking-[0.08em] uppercase text-danger cursor-pointer hover:bg-danger/5"
              >
                Remover
              </button>
            )}
          </div>
          <p className="text-[11px] text-ink-caption m-0">
            JPG, PNG, GIF ou WEBP (máx. 5 MB){dicaLogo ? ' · Para logos, prefira PNG transparente.' : ''}
          </p>
        </div>
      </div>
    </div>
  )
}

export function SeletorCor({ valor, onChange, rotulo }) {
  const hexAtual = resolverHexCor(valor)
  const selecionada = PALETA_CORES_IEFC.find((c) => c.valor === valor || c.hex.toLowerCase() === String(valor || '').toLowerCase())

  return (
    <div>
      <span className={LABEL_CLS}>
        {rotulo}
        {selecionada ? ` · ${selecionada.nome}` : ' · Cor personalizada'}
      </span>
      <div className="flex flex-wrap items-center gap-2 mt-2">
        {PALETA_CORES_IEFC.map((cor) => {
          const ativa = valor === cor.valor || hexAtual.toLowerCase() === cor.hex.toLowerCase()
          return (
            <button
              key={cor.valor}
              type="button"
              onClick={() => onChange(cor.valor)}
              title={cor.nome}
              className={`inline-flex items-center gap-2 px-3 py-1.5 rounded-md2 border text-[12px] cursor-pointer transition-colors ${
                ativa ? 'border-navy bg-cream text-navy font-medium' : 'border-border bg-white text-ink-soft hover:border-teal-accessible'
              }`}
            >
              <span
                className="w-3.5 h-3.5 rounded-full border border-black/10 shrink-0"
                style={{ backgroundColor: cor.hex }}
              />
              {cor.nome}
            </button>
          )
        })}

        <label className="inline-flex items-center gap-2 px-3 py-1.5 rounded-md2 border border-border bg-white text-[12px] text-ink-soft cursor-pointer hover:border-teal-accessible">
          <input
            type="color"
            value={hexAtual}
            onChange={(e) => onChange(e.target.value)}
            className="w-4 h-4 p-0 border-0 bg-transparent cursor-pointer"
          />
          Outra cor
        </label>
      </div>
    </div>
  )
}

export function SeletorIcone({ valor, onChange, rotulo }) {
  const [aberto, setAberto] = useState(false)
  const [busca, setBusca] = useState('')

  const atual = ICONES_IEFC.find((i) => i.valor === valor)
  const filtrados = ICONES_IEFC.filter((i) =>
    i.nome.toLowerCase().includes(busca.trim().toLowerCase())
  )

  return (
    <div>
      <span className={LABEL_CLS}>{rotulo}</span>
      <div className="mt-2">
        <button
          type="button"
          onClick={() => setAberto((v) => !v)}
          className="inline-flex items-center gap-2.5 px-3.5 py-2 rounded-md2 border border-input-border bg-surface-input text-[13px] text-navy cursor-pointer hover:border-teal-accessible"
        >
          <i className={`ph ${valor || 'ph-sparkle'} text-[18px] text-teal-accessible`} />
          <span>{atual ? atual.nome : 'Ícone personalizado'}</span>
          <i className={`ph-light ${aberto ? 'ph-caret-up' : 'ph-caret-down'} text-[14px] text-ink-caption`} />
        </button>

        {aberto && (
          <div className="mt-2 border border-border rounded-md2 p-3 bg-surface-input space-y-3">
            <input
              type="text"
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
              placeholder="Buscar ícone (ex.: ciência, planta, aula)..."
              className="w-full border border-input-border bg-white rounded-md2 px-3 py-2 text-[13px] focus:border-teal-accessible focus:outline-none"
            />
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-2 max-h-56 overflow-y-auto">
              {filtrados.map((icone) => {
                const selecionado = valor === icone.valor
                return (
                  <button
                    key={icone.valor}
                    type="button"
                    onClick={() => {
                      onChange(icone.valor)
                      setAberto(false)
                    }}
                    className={`flex items-center gap-2 px-2.5 py-2 rounded-md2 border text-left text-[12px] cursor-pointer transition-colors ${
                      selecionado
                        ? 'border-teal-accessible bg-teal-pale/40 text-navy font-medium'
                        : 'border-border bg-white text-ink-soft hover:border-teal-accessible'
                    }`}
                  >
                    <i className={`ph ${icone.valor} text-[18px] text-teal-accessible shrink-0`} />
                    <span className="truncate">{icone.nome}</span>
                  </button>
                )
              })}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}


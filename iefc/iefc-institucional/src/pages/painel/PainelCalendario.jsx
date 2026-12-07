import { useCallback, useEffect, useMemo, useState } from 'react'
import FullCalendar from '@fullcalendar/react'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import interactionPlugin from '@fullcalendar/interaction'
import ptBrLocale from '@fullcalendar/core/locales/pt-br'
import Button from '../../components/Button'
import Layout from '../../components/Layout'
import PageHeader from '../../components/PageHeader'
import Skeleton from '../../components/ui/Skeleton'
import EmptyState from '../../components/ui/EmptyState'
import { useToast } from '../../contexts/ToastContext'
import {
  atualizarEventoCalendario,
  criarEventoCalendario,
  excluirEvento,
  listarEventosCalendario,
} from '../../services/eventos'

const INPUT_CLS =
  'w-full mt-1.5 border border-input-border bg-surface-input rounded-md2 px-3 py-2.5 text-sm focus:border-teal-accessible focus:outline-none'
const LABEL_CLS = 'font-label text-[10px] tracking-[0.1em] uppercase text-ink-caption'

const FORM_VAZIO = {
  titulo: '',
  descricao: '',
  data: '',
  dataFim: '',
  horaInicio: '',
  horaFim: '',
  local: '',
  categoria: '',
  status: 'ATIVO',
  publico: false,
}

function formatarDataIso(evento) {
  if (!evento.data) return undefined
  return evento.horaInicio ? `${evento.data}T${evento.horaInicio}` : evento.data
}

function formatarFimIso(evento) {
  const dataBase = evento.dataFim || evento.data
  if (!dataBase) return undefined
  if (evento.horaFim) return `${dataBase}T${evento.horaFim}`
  if (evento.dataFim && evento.dataFim !== evento.data) {
    // FullCalendar trata end de dia inteiro como exclusivo; soma 1 dia em UTC
    const [ano, mes, dia] = evento.dataFim.split('-').map(Number)
    const d = new Date(Date.UTC(ano, mes - 1, dia + 1))
    return d.toISOString().slice(0, 10)
  }
  return undefined
}

export default function PainelCalendario() {
  const { mostrarToast } = useToast()
  const [eventos, setEventos] = useState(null)
  const [erro, setErro] = useState('')
  const [editandoId, setEditandoId] = useState(null)
  const [form, setForm] = useState(FORM_VAZIO)
  const [erroForm, setErroForm] = useState('')
  const [enviando, setEnviando] = useState(false)

  const carregar = useCallback(async () => {
    setErro('')
    try {
      setEventos(await listarEventosCalendario())
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  const set = (campo) => (e) =>
    setForm((f) => ({
      ...f,
      [campo]: e.target.type === 'checkbox' ? e.target.checked : e.target.value,
    }))

  function limparFormulario() {
    setEditandoId(null)
    setForm(FORM_VAZIO)
    setErroForm('')
  }

  function aoClicarData(info) {
    setEditandoId(null)
    setErroForm('')
    const data = info.dateStr.slice(0, 10)
    const hora = !info.allDay && info.dateStr.includes('T') ? info.dateStr.slice(11, 16) : ''
    setForm({ ...FORM_VAZIO, data, dataFim: data, horaInicio: hora })
  }

  function aoClicarEvento(info) {
    const ev = eventos?.find((item) => String(item.id) === String(info.event.id))
    if (!ev) return
    setEditandoId(ev.id)
    setErroForm('')
    setForm({
      titulo: ev.titulo ?? '',
      descricao: ev.descricao ?? '',
      data: ev.data ?? '',
      dataFim: ev.dataFim ?? ev.data ?? '',
      horaInicio: ev.horaInicio ? ev.horaInicio.slice(0, 5) : '',
      horaFim: ev.horaFim ? ev.horaFim.slice(0, 5) : '',
      local: ev.local ?? '',
      categoria: ev.categoria ?? '',
      status: ev.status ?? 'ATIVO',
      publico: Boolean(ev.publico),
    })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setErroForm('')

    if (form.dataFim && form.dataFim < form.data) {
      setErroForm('A data de término não pode ser anterior à data de início.')
      return
    }
    if ((!form.dataFim || form.dataFim === form.data) && form.horaInicio && form.horaFim && form.horaFim < form.horaInicio) {
      setErroForm('A hora de término não pode ser anterior à hora de início.')
      return
    }

    const payload = {
      titulo: form.titulo.trim(),
      descricao: form.descricao.trim() || null,
      data: form.data,
      dataFim: form.dataFim || form.data,
      horaInicio: form.horaInicio || null,
      horaFim: form.horaFim || null,
      local: form.local.trim() || null,
      categoria: form.categoria.trim() || null,
      status: form.status,
      publico: form.publico,
    }

    setEnviando(true)
    try {
      if (editandoId) {
        await atualizarEventoCalendario(editandoId, payload)
        mostrarToast({ tipo: 'sucesso', mensagem: 'Evento atualizado com sucesso.' })
      } else {
        await criarEventoCalendario(payload)
        mostrarToast({ tipo: 'sucesso', mensagem: 'Evento criado com sucesso.' })
      }
      limparFormulario()
      await carregar()
    } catch (e2) {
      if (e2.status !== 429) setErroForm(e2.message)
    } finally {
      setEnviando(false)
    }
  }

  async function handleExcluir() {
    if (!editandoId) return
    setEnviando(true)
    try {
      await excluirEvento(editandoId)
      mostrarToast({ tipo: 'sucesso', mensagem: 'Evento excluído.' })
      limparFormulario()
      await carregar()
    } catch (e2) {
      if (e2.status !== 429) setErroForm(e2.message)
    } finally {
      setEnviando(false)
    }
  }

  const eventosCalendario = useMemo(
    () =>
      (eventos ?? []).map((ev) => ({
        id: String(ev.id),
        title: ev.publico ? `${ev.titulo} (Público)` : ev.titulo,
        start: formatarDataIso(ev),
        end: formatarFimIso(ev),
        allDay: !ev.horaInicio,
        backgroundColor:
          ev.status === 'CANCELADO' ? '#64748b' : ev.publico ? '#0d7377' : '#1b2a4a',
        borderColor: 'transparent',
      })),
    [eventos],
  )

  return (
    <Layout>
      <PageHeader
        eyebrow="Painel de gestão"
        title="Calendário de eventos"
        lead="Gerencie a agenda interna do IEFC e escolha quais eventos aparecem na página inicial do site."
      />
      <section className="px-6 md:px-10 py-14">
        <div className="max-w-content mx-auto grid grid-cols-1 lg:grid-cols-[1.45fr_1fr] gap-8 items-start">
          <div className="bg-white border border-border rounded-lg2 shadow-card p-6">
            {!eventos && !erro && <Skeleton className="h-[500px]" />}

            {erro && (
              <EmptyState
                icone="ph-light ph-warning-circle"
                titulo="Não foi possível carregar os eventos"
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

            {eventos && (
              <>
                <div className="flex flex-wrap items-center gap-4 mb-4 text-[12px] text-ink-soft">
                  <span className="inline-flex items-center gap-1.5">
                    <span className="w-3 h-3 rounded-sm bg-navy inline-block" /> Interno
                  </span>
                  <span className="inline-flex items-center gap-1.5">
                    <span className="w-3 h-3 rounded-sm bg-teal-accessible inline-block" /> Público (site)
                  </span>
                  <span className="inline-flex items-center gap-1.5">
                    <span className="w-3 h-3 rounded-sm bg-slate-500 inline-block" /> Cancelado
                  </span>
                </div>
                <FullCalendar
                  plugins={[dayGridPlugin, timeGridPlugin, interactionPlugin]}
                  initialView="dayGridMonth"
                  locale={ptBrLocale}
                  headerToolbar={{
                    left: 'prev,next today',
                    center: 'title',
                    right: 'dayGridMonth,timeGridWeek',
                  }}
                  events={eventosCalendario}
                  dateClick={aoClicarData}
                  eventClick={aoClicarEvento}
                  height="auto"
                />
              </>
            )}
          </div>

          <form
            onSubmit={handleSubmit}
            className="bg-white border border-border rounded-lg2 shadow-card p-6 space-y-4"
          >
            <div className="flex items-center justify-between">
              <h2 className="font-display font-medium text-navy text-[18px]">
                {editandoId ? 'Editar evento' : 'Novo evento'}
              </h2>
              {editandoId && (
                <button
                  type="button"
                  onClick={limparFormulario}
                  className="font-label text-[11px] tracking-[0.08em] uppercase text-teal-accessible cursor-pointer"
                >
                  Novo
                </button>
              )}
            </div>

            {erroForm && (
              <div className="flex items-start gap-2 bg-danger/10 border border-danger/30 rounded-md2 px-3 py-2.5">
                <i className="ph-light ph-warning-circle text-danger text-[16px] mt-0.5" />
                <p className="text-[13px] text-danger m-0">{erroForm}</p>
              </div>
            )}

            <label className="block">
              <span className={LABEL_CLS}>Título *</span>
              <input required value={form.titulo} onChange={set('titulo')} className={INPUT_CLS} />
            </label>

            <label className="block">
              <span className={LABEL_CLS}>Descrição</span>
              <textarea rows={3} value={form.descricao} onChange={set('descricao')} className={INPUT_CLS} />
            </label>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <label className="block">
                <span className={LABEL_CLS}>Data de início *</span>
                <input type="date" required value={form.data} onChange={set('data')} className={INPUT_CLS} />
              </label>
              <label className="block">
                <span className={LABEL_CLS}>Data de término</span>
                <input type="date" value={form.dataFim} onChange={set('dataFim')} className={INPUT_CLS} />
              </label>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <label className="block">
                <span className={LABEL_CLS}>Hora de início</span>
                <input type="time" value={form.horaInicio} onChange={set('horaInicio')} className={INPUT_CLS} />
              </label>
              <label className="block">
                <span className={LABEL_CLS}>Hora de término</span>
                <input type="time" value={form.horaFim} onChange={set('horaFim')} className={INPUT_CLS} />
              </label>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <label className="block">
                <span className={LABEL_CLS}>Local</span>
                <input
                  value={form.local}
                  onChange={set('local')}
                  placeholder="Ex.: Online ou São Paulo"
                  className={INPUT_CLS}
                />
              </label>
              <label className="block">
                <span className={LABEL_CLS}>Categoria</span>
                <input
                  value={form.categoria}
                  onChange={set('categoria')}
                  placeholder="Ex.: Palestra, Oficina"
                  className={INPUT_CLS}
                />
              </label>
            </div>

            <label className="block">
              <span className={LABEL_CLS}>Status</span>
              <select value={form.status} onChange={set('status')} className={INPUT_CLS}>
                <option value="ATIVO">Ativo</option>
                <option value="EM_ANALISE">Em análise</option>
                <option value="FECHADO">Fechado</option>
                <option value="CANCELADO">Cancelado</option>
              </select>
            </label>

            <label className="flex items-center gap-2.5 pt-1 cursor-pointer">
              <input type="checkbox" checked={form.publico} onChange={set('publico')} />
              <span className="text-[13px] text-ink-soft">Exibir na agenda pública do site</span>
            </label>

            <div className="flex flex-wrap gap-3 pt-2">
              <Button
                variant="amber"
                icon={editandoId ? 'ph-check' : 'ph-plus'}
                type="submit"
                disabled={enviando}
                className="flex-1 disabled:opacity-60 disabled:cursor-not-allowed"
              >
                {enviando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Criar evento'}
              </Button>
              {editandoId && (
                <button
                  type="button"
                  onClick={handleExcluir}
                  disabled={enviando}
                  className="px-4 py-2.5 rounded-md2 border border-danger/40 text-danger font-label text-[12px] tracking-[0.08em] uppercase cursor-pointer hover:bg-danger/5"
                >
                  Excluir
                </button>
              )}
            </div>
          </form>
        </div>
      </section>
    </Layout>
  )
}


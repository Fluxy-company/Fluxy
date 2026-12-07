import { api } from './api'

export function listarEventosCalendario(inicio, fim) {
  const params = new URLSearchParams()
  if (inicio) params.set('inicio', inicio)
  if (fim) params.set('fim', fim)
  const qs = params.toString()
  return api(qs ? `/eventos?${qs}` : '/eventos')
}

export function listarEventosPublicos() {
  return api('/eventos/publicos', { auth: false })
}

export function criarEventoCalendario(dados) {
  return api('/eventos/calendario', { method: 'POST', body: dados })
}

export function atualizarEventoCalendario(id, dados) {
  return api(`/eventos/calendario/${id}`, { method: 'PUT', body: dados })
}

export function excluirEvento(id) {
  return api(`/eventos/${id}`, { method: 'DELETE' })
}


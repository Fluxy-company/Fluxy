import { api } from './api'

const BASE_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1').replace(/\/+$/, '')

export function listarDocumentos() {
  return api('/documentos', { auth: false })
}

export function enviarDocumento(arquivo, titulo) {
  const form = new FormData()
  form.append('arquivo', arquivo)
  if (titulo && titulo.trim()) {
    form.append('titulo', titulo.trim())
  }
  return api('/documentos', { method: 'POST', body: form, isForm: true })
}

export function excluirDocumento(id) {
  return api(`/documentos/${id}`, { method: 'DELETE' })
}

export async function baixarDocumento(id, nomeOriginal) {
  const response = await fetch(`${BASE_URL}/documentos/${id}/download`)
  if (!response.ok) {
    throw new Error('Não foi possível baixar o documento.')
  }
  const blob = await response.blob()
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = nomeOriginal || 'documento'
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

import { api } from './api'

export function obterConteudosPublicados() {
  return api('/conteudo-site', { auth: false })
}

export function listarConteudosParaEdicao() {
  return api('/conteudo-site/admin')
}

export function salvarRascunho(chave, valor) {
  return api(`/conteudo-site/${chave}/rascunho`, {
    method: 'PUT',
    body: { valor: JSON.stringify(valor) },
  })
}

export function publicarConteudo(chave) {
  return api(`/conteudo-site/${chave}/publicar`, { method: 'POST' })
}

export function descartarRascunho(chave) {
  return api(`/conteudo-site/${chave}/rascunho`, { method: 'DELETE' })
}

export function listarVersoes(chave) {
  return api(`/conteudo-site/${chave}/versoes`)
}

export function restaurarVersao(chave, versaoId) {
  return api(`/conteudo-site/${chave}/versoes/${versaoId}/restaurar`, { method: 'POST' })
}

export function enviarImagem(arquivo) {
  const form = new FormData()
  form.append('arquivo', arquivo)
  return api('/conteudo-site/imagens', { method: 'POST', body: form, isForm: true })
}


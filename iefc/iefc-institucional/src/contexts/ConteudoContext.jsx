import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { obterConteudosPublicados } from '../services/conteudo'

const ConteudoContext = createContext({})
const RecarregarConteudoContext = createContext(async () => {})
let requisicaoInicial = null

function parsearConteudos(dados) {
  if (!dados) return {}
  const convertidos = {}
  Object.entries(dados).forEach(([chave, texto]) => {
    try {
      convertidos[chave] = JSON.parse(texto)
    } catch {
      // conteúdo inválido: a página usa o valor padrão
    }
  })
  return convertidos
}

export function ConteudoProvider({ children }) {
  const [conteudos, setConteudos] = useState({})

  const recarregar = useCallback(async (forcar = true) => {
    try {
      if (forcar || !requisicaoInicial) {
        requisicaoInicial = obterConteudosPublicados().finally(() => {
          requisicaoInicial = null
        })
      }
      const dados = await requisicaoInicial
      setConteudos(parsearConteudos(dados))
    } catch {
      // sem conexão com a API: as páginas usam o valor padrão
    }
  }, [])

  useEffect(() => {
    let ativo = true
    if (!requisicaoInicial) {
      requisicaoInicial = obterConteudosPublicados().finally(() => {
        requisicaoInicial = null
      })
    }
    requisicaoInicial
      .then((dados) => {
        if (ativo && dados) setConteudos(parsearConteudos(dados))
      })
      .catch(() => {
        // sem conexão com a API: as páginas usam o valor padrão
      })
    return () => {
      ativo = false
    }
  }, [])

  const valor = useMemo(() => conteudos, [conteudos])
  return (
    <RecarregarConteudoContext.Provider value={recarregar}>
      <ConteudoContext.Provider value={valor}>{children}</ConteudoContext.Provider>
    </RecarregarConteudoContext.Provider>
  )
}

export function useRecarregarConteudo() {
  return useContext(RecarregarConteudoContext)
}

function ehObjeto(valor) {
  return valor !== null && typeof valor === 'object' && !Array.isArray(valor)
}

function mesclar(padrao, salvo) {
  if (!ehObjeto(padrao) || !ehObjeto(salvo)) return salvo
  const resultado = { ...padrao }
  Object.keys(salvo).forEach((campo) => {
    resultado[campo] = mesclar(padrao[campo], salvo[campo])
  })
  return resultado
}

export function useConteudo(chave, padrao) {
  const conteudos = useContext(ConteudoContext)
  const salvo = conteudos[chave]
  return useMemo(() => (salvo === undefined ? padrao : mesclar(padrao, salvo)), [salvo, padrao])
}


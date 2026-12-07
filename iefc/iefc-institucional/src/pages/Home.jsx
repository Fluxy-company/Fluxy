import { useEffect, useState } from 'react'
import Layout from '../components/Layout'
import Button from '../components/Button'
import Eyebrow from '../components/Eyebrow'
import AnimatedStat from '../components/AnimatedStat'
import FaixaContinuar from '../components/FaixaContinuar'
import FaixaAcessoRapido from '../components/FaixaAcessoRapido'
import { useAuth } from '../contexts/AuthContext'
import { stats as statsPadrao, programs as programsPadrao, featuredCourses as featuredCoursesPadrao, agendaHome as agendaHomePadrao, textosHome as textosHomePadrao } from '../data/siteData'
import { useConteudo } from '../contexts/ConteudoContext'
import { listarEventosPublicos } from '../services/eventos'

const MESES = ['JAN', 'FEV', 'MAR', 'ABR', 'MAI', 'JUN', 'JUL', 'AGO', 'SET', 'OUT', 'NOV', 'DEZ']

function converterEventoParaAgenda(ev) {
  const [, mes, dia] = (ev.data || '').split('-')
  const tipo = [ev.categoria, ev.local].filter(Boolean).join(' · ') || 'Evento IEFC'
  return { id: ev.id, day: dia || '--', month: MESES[Number(mes) - 1] || '', type: tipo, title: ev.titulo }
}

export default function Home() {
  const stats = useConteudo('stats', statsPadrao)
  const programs = useConteudo('programs', programsPadrao)
  const featuredCourses = useConteudo('featuredCourses', featuredCoursesPadrao)
  const agendaHome = useConteudo('agendaHome', agendaHomePadrao)
  const t = useConteudo('textosHome', textosHomePadrao)
  const { estaLogado, usuario, ehAluno, podeGerir, ehAdmin } = useAuth()
  const [eventosPublicos, setEventosPublicos] = useState(null)

  useEffect(() => {
    let ativo = true
    listarEventosPublicos()
      .then((lista) => {
        if (ativo && Array.isArray(lista) && lista.length > 0) {
          setEventosPublicos(lista.slice(0, 3).map(converterEventoParaAgenda))
        }
      })
      .catch(() => {})
    return () => {
      ativo = false
    }
  }, [])

  const itensAgenda = eventosPublicos ?? agendaHome

  return (
    <Layout>

      <section className="relative px-6 md:px-10 pt-20 md:pt-24 pb-16 md:pb-[84px] bg-navy overflow-hidden">
        {t.heroImagem ? (
          <>
            <img
              src={t.heroImagem}
              alt=""
              aria-hidden="true"
              className="absolute inset-0 w-full h-full object-cover opacity-25"
            />
            <div className="absolute inset-0 bg-navy/60" aria-hidden="true" />
          </>
        ) : (
          <div
            className="absolute inset-0 opacity-[0.12]"
            style={{
              backgroundImage:
                'radial-gradient(circle at 20% 20%, var(--teal) 0%, transparent 45%), radial-gradient(circle at 80% 70%, var(--amber) 0%, transparent 40%)',
            }}
          />
        )}
        <div className="relative max-w-content mx-auto">
          <div className="font-label text-[12px] tracking-[0.28em] uppercase text-on-dark-accent mb-6">
            {t.heroEyebrow}
          </div>
          <h1 className="font-display font-bold text-[42px] md:text-[64px] leading-[1.03] tracking-heroLs text-white mb-[22px] max-w-[900px] text-balance">
            {t.heroInicio} <span className="text-amber">{t.heroDestaque}</span> {t.heroFim}
          </h1>
          <p className="text-[17px] md:text-lead leading-relaxed text-on-dark max-w-[660px] m-0">
            {t.heroTexto}
          </p>
          <div className="flex gap-3.5 mt-8 flex-wrap">
            <Button to="/apoie">{t.heroBotao}</Button>
          </div>
        </div>
      </section>

      {estaLogado && ehAluno && <FaixaContinuar usuario={usuario} />}
      {estaLogado && podeGerir && <FaixaAcessoRapido ehAdmin={ehAdmin} />}

      <section className="px-6 md:px-10 py-14 bg-cream border-b border-border-warm">
        <div className="max-w-content mx-auto">
          <div className="flex items-center gap-2.5 mb-7">
            <span className="font-label text-[11px] tracking-[0.16em] uppercase text-teal-accessible">
              {t.statsLegenda}
            </span>
          </div>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-6">
            {stats.map((s) => (
              <AnimatedStat key={s.label} {...s} />
            ))}
          </div>
        </div>
      </section>

      <section className="px-6 md:px-10 py-16 md:py-[72px] bg-white">
        <div className="max-w-content mx-auto">
          <Eyebrow>{t.programasEyebrow}</Eyebrow>
          <h2 className="font-display font-bold text-[28px] md:text-[34px] text-navy mb-8">
            {t.programasTitulo}
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
            {programs.map((p) => (
              <div
                key={p.slug || p.title}
                className={`border border-border rounded-lg2 overflow-hidden bg-white ${p.link ? 'lift cursor-pointer' : ''}`}
              >
                <div className="h-2" style={{ background: p.tint }} />
                {p.imagem && (
                  <img
                    src={p.imagem}
                    alt={p.title}
                    className="w-full h-40 object-cover border-b border-border"
                    loading="lazy"
                  />
                )}
                <div className="px-[26px] pt-[26px] pb-7">
                  <div className="flex items-center justify-between">
                    <span
                      className={`font-label text-[10px] tracking-[0.14em] uppercase ${
                        p.status === 'Aberto' ? 'text-teal-accessible' : 'text-ink-caption'
                      }`}
                    >
                      {p.status}
                    </span>
                    <i className={`ph ${p.icon} text-[24px]`} style={{ color: p.link ? 'var(--navy)' : p.tint }} />
                  </div>
                  <h3 className="font-display font-bold text-[24px] text-navy mt-3 mb-2">{p.title}</h3>
                  <p className="text-[15px] leading-[1.55] text-ink-soft m-0 mb-3.5">{p.desc}</p>
                  {p.link && (
                    <span className="font-label text-[12px] tracking-[0.06em] uppercase text-teal-accessible inline-flex items-center gap-1.5">
                      {t.programasSaibaMais} <i className="ph ph-arrow-right" />
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="px-6 md:px-10 pb-16 md:pb-18 bg-white">
        <div className="max-w-content mx-auto border border-border rounded-lg2 bg-cream p-8 md:p-10 grid grid-cols-1 md:grid-cols-[1.4fr_1fr] gap-8 items-center">
          <div>
            <Eyebrow>{t.cursosEyebrow}</Eyebrow>
            <h2 className="font-display font-bold text-[26px] md:text-[30px] text-navy mb-3">
              {t.cursosTitulo}
            </h2>
            <p className="text-[16px] leading-relaxed text-ink-soft mb-5 max-w-[460px]">
              {t.cursosTexto}
            </p>
            <Button to="/cursos" variant="navy">
              {t.cursosBotao}
            </Button>
          </div>
          <div className="flex flex-col gap-3">
            {featuredCourses.map((c) => (
              <div
                key={c.title}
                className="bg-white border border-border rounded-md2 px-[18px] py-4 flex items-center gap-3.5"
              >
                {c.imagem ? (
                  <img
                    src={c.imagem}
                    alt={c.title}
                    className="w-12 h-12 rounded-md2 object-cover shrink-0 border border-border"
                    loading="lazy"
                  />
                ) : (
                  <i className={`ph ${c.icon} text-[24px] text-teal-accessible`} />
                )}
                <div>
                  <div className="font-display font-medium text-[15px] text-navy">{c.title}</div>
                  <div className="text-[12px] text-ink-caption">{c.modules}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="px-6 md:px-10 pb-16 md:pb-20 bg-white">
        <div className="max-w-content mx-auto">
          <div className="flex items-end justify-between mb-6 flex-wrap gap-3">
            <div>
              <Eyebrow className="mb-2.5">{t.agendaEyebrow}</Eyebrow>
              <h2 className="font-display font-bold text-[28px] md:text-[30px] text-navy m-0">
                {t.agendaTitulo}
              </h2>
            </div>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {itensAgenda.map((a) => (
              <div key={a.id ?? a.title} className="border border-border rounded-lg2 p-[22px] flex gap-4">
                <div className="text-center shrink-0">
                  <div className="font-label font-bold text-[26px] text-amber leading-none">{a.day}</div>
                  <div className="font-label text-[11px] tracking-[0.1em] uppercase text-ink-soft">{a.month}</div>
                </div>
                <div>
                  <div className="font-label text-[10px] tracking-[0.12em] uppercase text-teal-accessible">
                    {a.type}
                  </div>
                  <div className="font-display font-medium text-[16px] text-navy mt-1">{a.title}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="px-6 md:px-10 pb-16 md:pb-20 bg-white">
        <div className="max-w-content mx-auto rounded-xl2 overflow-hidden bg-navy grid grid-cols-1 md:grid-cols-[1.5fr_1fr] items-stretch">
          <div className="p-8 md:p-[52px_48px]">
            <i className="ph ph-hand-heart text-[34px] text-amber-light" />
            <h2 className="font-display font-bold text-[26px] md:text-[30px] text-white mt-4 mb-3 leading-[1.15]">
              {t.apoieTitulo}
            </h2>
            <p className="text-[16px] leading-relaxed text-on-dark mb-6 max-w-[480px]">
              {t.apoieTexto}
            </p>
            <Button to="/apoie">{t.apoieBotao}</Button>
          </div>
          <div className="bg-teal-accessible flex items-center justify-center p-10 text-center">
            <div>
              <div className="font-label font-bold text-[52px] md:text-[68px] text-white leading-none">{t.apoieNumero}</div>
              <div className="font-label text-[11px] tracking-[0.18em] uppercase text-teal-pale mt-3">
                {t.apoieNumeroLegenda}
              </div>
            </div>
          </div>
        </div>
      </section>
    </Layout>
  )
}

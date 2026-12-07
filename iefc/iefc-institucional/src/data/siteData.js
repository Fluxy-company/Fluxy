import fabianaFoto from '../assets/images/equipe/fabiana.jpeg'
import andreaFoto from '../assets/images/equipe/andrea.jpg'

export const identidade = {
  logoPrincipal: '/iefc-azul.svg',
  logoRodape: '/iefc-branco.svg',
}

export const navLinks = [
  { label: 'Quem Somos', to: '/quem-somos' },
  { label: 'O que fazemos', to: '/o-que-fazemos' },
  { label: 'Cursos', to: '/cursos' },
  { label: 'Transparência', to: '/transparencia' },
  { label: 'Blog / Notícias', to: '/blog' },
  { label: 'Contato', to: '/contato' },
]

export const stats = [
  { icon: 'ph-flask', target: 320, label: 'Atividades realizadas' },
  { icon: 'ph-map-pin', target: 12, label: 'Cidades atingidas' },
  { icon: 'ph-chalkboard-teacher', target: 1800, label: 'Professores impactados' },
  { icon: 'ph-users-three', target: 3200, label: 'Estudantes impactados' },
]

export const programs = [
  {
    slug: 'lumina',
    title: 'Lúmina',
    status: 'Aberto',
    icon: 'ph-student',
    tint: 'var(--teal)',
    desc: 'Para alunos do ensino médio. Física moderna e Ciência de ponta, ao alcance de quem quiser.',
    link: true,
    imagem: '',
  },
  {
    slug: 'verita',
    title: 'Vérita',
    status: 'Em breve',
    icon: 'ph-chalkboard-teacher',
    tint: 'var(--blue-gray)',
    desc: 'Formação continuada de professores da rede pública, com material pronto para a sala de aula.',
    link: false,
    imagem: '',
  },
  {
    slug: 'anima',
    title: 'Ânima',
    status: 'Em breve',
    icon: 'ph-sparkle',
    tint: 'var(--teal)',
    desc: 'Divulgação científica para entusiastas: Ciência avançada em linguagem acessível a todos.',
    link: false,
    imagem: '',
  },
  {
    slug: 'bolsas',
    title: 'Bolsas',
    status: 'Em breve',
    icon: 'ph-graduation-cap',
    tint: 'var(--navy)',
    desc: 'Apoio a jovens talentos para que origem nenhuma seja obstáculo à carreira científica.',
    link: false,
    imagem: '',
  },
]

export const featuredCourses = [
  { title: 'Introdução à Física Moderna', modules: '6 módulos · certificado', icon: 'ph-monitor-play', imagem: '' },
  { title: 'Genética no dia a dia', modules: '4 módulos · certificado', icon: 'ph-dna', imagem: '' },
]

export const agendaHome = [
  { day: '18', month: 'JUL', type: 'Presencial · São Paulo', title: 'Lúmina — Encontro de Eletromagnetismo' },
  { day: '02', month: 'AGO', type: 'Online · ao vivo', title: 'Palestra: Ciência contra a desinformação' },
  { day: '14', month: 'AGO', type: 'Projeto Plantas', title: 'Oficina de botânica experimental' },
]

export const equipe = [
  { nome: 'Fabiana Botelho Kneubil', papel: 'Diretoria Operacional', foto: fabianaFoto },
  { nome: 'Andrea Mometi Gomes', papel: 'Diretora Presidente', foto: andreaFoto },
  { nome: 'Colaboradores', papel: 'Núcleo de pesquisa e parcerias', foto: null },
]

export const agenda = [
  { day: '02', month: 'Ago', type: 'Online · ao vivo', title: 'Palestra: Ciência contra a desinformação' },
  { day: '14', month: 'Ago', type: 'Projeto Plantas', title: 'Oficina de botânica experimental' },
  { day: '28', month: 'Ago', type: 'Presencial · São Paulo', title: 'Encontro Lúmina — Física Moderna' },
  { day: '12', month: 'Set', type: 'Online · inscrições', title: 'Abertura da nova turma de cursos' },
]

export const docs = [
  { name: 'Estatuto social / Termo de posse', status: 'Disponível', color: 'var(--teal-accessible)' },
  { name: 'ATA / Assembleia geral', status: 'Disponível', color: 'var(--teal-accessible)' },
  { name: 'Regimento interno', status: 'Em breve', color: 'var(--ink-caption)' },
  { name: 'Código de conduta e ética', status: 'Em breve', color: 'var(--ink-caption)' },
  { name: 'Política de proteção de dados (LGPD)', status: 'Em breve', color: 'var(--ink-caption)' },
  { name: 'Resultado da auditoria 2026', status: 'Em breve', color: 'var(--ink-caption)' },
]

export const courses = [
  { title: 'Introdução à Física Moderna', tag: 'Ensino médio', modules: '6 módulos', icon: 'ph-atom', tint: 'var(--teal)', imagem: '' },
  { title: 'Genética no dia a dia', tag: 'Ciência aberta', modules: '4 módulos', icon: 'ph-dna', tint: 'var(--teal-accessible)', imagem: '' },
  { title: 'Eletromagnetismo para professores', tag: 'Formação docente', modules: '8 módulos', icon: 'ph-lightning', tint: 'var(--navy)', imagem: '' },
  { title: 'Astronomia observacional', tag: 'Entusiastas', modules: '5 módulos', icon: 'ph-planet', tint: 'var(--blue-gray)', imagem: '' },
  { title: 'Botânica experimental', tag: 'Projeto Plantas', modules: '4 módulos', icon: 'ph-plant', tint: 'var(--teal)', imagem: '' },
  { title: 'Ciência contra a desinformação', tag: 'Palestra', modules: '1 encontro', icon: 'ph-shield-check', tint: 'var(--teal-accessible)', imagem: '' },
]

export const valores = [
  { title: 'Rigor e verdade científica', desc: 'Compromisso com o método científico, a ética e a produção de conhecimento factual e transformador.', icon: 'ph-flask' },
  { title: 'Equidade na educação', desc: 'O acesso à Ciência de qualidade é um direito de todos, com foco na democratização do saber para a rede pública.', icon: 'ph-scales' },
  { title: 'Didática humanizada e empática', desc: 'Transmitir conhecimento de forma acessível, estimulando o encantamento, a curiosidade e o pensamento crítico.', icon: 'ph-hand-heart' },
  { title: 'Colaboração e voluntariado', desc: 'Valorização da construção coletiva de cientistas, educadores e entusiastas unidos por um mundo melhor.', icon: 'ph-users-three' },
  { title: 'Transparência e responsabilidade', desc: 'Compromisso ético e prestação de contas clara de todos os recursos recebidos e impactos gerados.', icon: 'ph-eye' },
]

export const apoiadores = [
  { name: 'Alvarez & Marsal', logo: '' },
  { name: 'Grupo Bisutti', logo: '' },
  { name: 'Casa do Damasco', logo: '' },
  { name: 'Grupo Terrá', logo: '' },
  { name: 'Casa Vasconcellos', logo: '' },
  { name: 'Celta Containers', logo: '' },
]

export const parceiros = [
  { name: 'Descomplica', logo: '' },
  { name: 'Finocchio & Ustra', logo: '' },
  { name: 'Overall Digital Agency', logo: '' },
  { name: 'Lúdica Filmes', logo: '' },
  { name: 'Instituto Principia', logo: '' },
]

export const recentes = [
  { date: 'Jul 2026', tag: 'Programa Lúmina', title: 'Encontro Lúmina reúne estudantes da rede pública', excerpt: 'Uma tarde de física moderna, experimentos e conversa direta com cientistas do Instituto.', imagem: '' },
  { date: 'Jul 2026', tag: 'Instituto', title: 'Equipe IEFC planeja o segundo semestre', excerpt: 'Novos programas, parcerias e a expansão das atividades para mais cidades.', imagem: '' },
  { date: 'Jun 2026', tag: 'Pesquisa', title: 'Projeto Eletromagnetismo avança em nova etapa', excerpt: 'Pesquisa em ensino de física moderna ganha novos experimentos e material didático.', imagem: '' },
]

export const depoimentos = [
  { quote: 'Nunca imaginei que entenderia física quântica ainda no ensino médio. O Lúmina mudou o que eu quero ser.', name: 'Marina S.', role: 'Aluna · rede pública', initials: 'MS' },
  { quote: 'Recebi materiais prontos para aplicar em sala. Meus alunos passaram a fazer perguntas que eu nunca tinha ouvido.', name: 'Prof. Carlos A.', role: 'Professor de Ciências', initials: 'CA' },
  { quote: 'Apoiar o IEFC é ver, em dados, o impacto de cada real investido na educação científica do Brasil.', name: 'Renata M.', role: 'Apoiadora institucional', initials: 'RM' },
]

export const posts = [
  { title: 'Como a física moderna chega à escola pública', tag: 'Divulgação', excerpt: 'Bastidores dos encontros do programa Lúmina e o que os alunos descobrem.', icon: 'ph-atom', tint: 'var(--teal)', imagem: '' },
  { title: 'Projeto Plantas: Ciência no jardim', tag: 'Pesquisa', excerpt: 'Botânica experimental como porta de entrada para o método científico.', icon: 'ph-plant', tint: 'var(--teal-accessible)', imagem: '' },
  { title: 'Ciência contra a desinformação', tag: 'Sociedade', excerpt: 'Por que a divulgação científica séria é ferramenta de cidadania.', icon: 'ph-shield-check', tint: 'var(--navy)', imagem: '' },
]

export const textosHome = {
  heroEyebrow: 'Instituto Educacional Futuro da Ciência',
  heroInicio: 'Mais',
  heroDestaque: 'LUZ',
  heroFim: 'sobre a Ciência',
  heroTexto:
    'O IEFC é uma organização sem fins lucrativos que reúne cientistas, educadores e empreendedores com o propósito de desenvolver e promover o conhecimento científico para o mundo.',
  heroBotao: 'Apoie o IEFC',
  heroImagem: '',
  statsLegenda: 'Números de impacto · atualizados via Power BI · há 2 h',
  programasEyebrow: 'Nossos programas',
  programasTitulo: 'Onde a Ciência acontece',
  programasSaibaMais: 'Saiba mais',
  cursosEyebrow: 'Plataforma de cursos',
  cursosTitulo: 'Cursos e palestras',
  cursosTexto: 'Catálogo aberto, inscrição e certificação — tudo em um só lugar.',
  cursosBotao: 'Ver catálogo',
  agendaEyebrow: 'Agenda',
  agendaTitulo: 'Próximas atividades',
  apoieTitulo: 'Apoie quem acende a LUZ da Ciência no Brasil',
  apoieTexto:
    'Em 2025, cada R$1 investido no IEFC impactou diretamente 3 estudantes com Ciência de qualidade na escola pública.',
  apoieBotao: 'Quero apoiar',
  apoieNumero: '1:3',
  apoieNumeroLegenda: 'real por estudante',
}

export const textosQuemSomos = {
  eyebrow: 'Quem somos',
  titulo: 'Cientistas, educadores e empreendedores pela Ciência',
  lead: 'Conheça a missão, os valores e as pessoas e organizações que tornam o IEFC possível.',
  bannerImagem: '',
  abaMissao: 'Missão e valores',
  abaEquipe: 'Equipe',
  abaParceiros: 'Parceiros',
  apoiadoresTitulo: 'Apoiadores',
  apoiadoresVazio: 'Nenhum apoiador cadastrado ainda.',
  parceirosTitulo: 'Parceiros institucionais',
}

export const titulosPaginas = {
  oQueFazemos: {
    eyebrow: 'O que fazemos',
    titulo: 'Programas que levam Ciência a mais gente',
    lead: 'Lúmina, Vérita, Ânima e Bolsas — cada um com um jeito próprio de aproximar a Ciência da sociedade.',
    imagem: '',
  },
  blog: {
    eyebrow: 'Blog / Notícias',
    titulo: 'Bastidores da Ciência no IEFC',
    lead: 'Histórias, pesquisas e novidades dos programas e projetos do Instituto.',
    imagem: '',
  },
  transparencia: {
    eyebrow: 'Transparência',
    titulo: 'Prestação de contas clara, para todo real investido',
    lead: 'Documentos institucionais, resultados de auditoria e a lista de quem torna o IEFC possível.',
    imagem: '',
  },
  apoie: {
    eyebrow: 'Apoie o IEFC',
    titulo: 'Apoie quem acende a LUZ da Ciência no Brasil',
    lead: 'Em 2025, cada R$1 investido no IEFC impactou diretamente 3 estudantes com Ciência de qualidade na escola pública.',
    imagem: '',
  },
}

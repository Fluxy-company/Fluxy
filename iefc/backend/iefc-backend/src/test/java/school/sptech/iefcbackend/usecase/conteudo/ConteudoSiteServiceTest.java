package school.sptech.iefcbackend.usecase.conteudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.iefcbackend.domain.entity.ConteudoSite;
import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ConteudoSiteRepositoryPort;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConteudoSiteServiceTest {

    @Mock
    private ConteudoSiteRepositoryPort repositoryPort;

    @InjectMocks
    private ConteudoSiteService service;

    @Test
    @DisplayName("Salvar rascunho cria o conteúdo quando a chave ainda não existe")
    void salvarRascunhoCriaConteudoNovo() {
        when(repositoryPort.findByChave("stats")).thenReturn(Optional.empty());
        when(repositoryPort.save(any(ConteudoSite.class))).thenAnswer(i -> i.getArgument(0));

        ConteudoSite salvo = service.salvarRascunho("stats", "[{\"a\":1}]", "admin@iefc.org.br");

        assertEquals("stats", salvo.getChave());
        assertEquals("[{\"a\":1}]", salvo.getValorRascunho());
        assertNull(salvo.getValorPublicado());
        assertEquals("admin@iefc.org.br", salvo.getAtualizadoPor());
    }

    @Test
    @DisplayName("Salvar rascunho rejeita JSON inválido")
    void salvarRascunhoRejeitaJsonInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.salvarRascunho("stats", "{nao-json", "x"));
        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Salvar rascunho rejeita chave inválida")
    void salvarRascunhoRejeitaChaveInvalida() {
        assertThrows(IllegalArgumentException.class, () -> service.salvarRascunho("../etc", "[]", "x"));
        assertThrows(IllegalArgumentException.class, () -> service.salvarRascunho("", "[]", "x"));
    }

    @Test
    @DisplayName("Publicar move o rascunho para o publicado e grava uma versão")
    void publicarMoveRascunhoEGravaVersao() {
        ConteudoSite conteudo = new ConteudoSite();
        conteudo.setChave("stats");
        conteudo.setValorRascunho("[1]");
        when(repositoryPort.findByChave("stats")).thenReturn(Optional.of(conteudo));
        when(repositoryPort.save(any(ConteudoSite.class))).thenAnswer(i -> i.getArgument(0));

        ConteudoSite publicado = service.publicar("stats", "admin");

        assertEquals("[1]", publicado.getValorPublicado());
        assertNull(publicado.getValorRascunho());
        verify(repositoryPort).saveVersao(any(ConteudoSiteVersao.class));
    }

    @Test
    @DisplayName("Publicar sem rascunho lança exceção")
    void publicarSemRascunhoLancaExcecao() {
        ConteudoSite conteudo = new ConteudoSite();
        conteudo.setChave("stats");
        when(repositoryPort.findByChave("stats")).thenReturn(Optional.of(conteudo));

        assertThrows(IllegalStateException.class, () -> service.publicar("stats", "admin"));
    }

    @Test
    @DisplayName("Publicar conteúdo inexistente lança RecursoNaoEncontradoException")
    void publicarInexistenteLancaExcecao() {
        when(repositoryPort.findByChave("stats")).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.publicar("stats", "admin"));
    }

    @Test
    @DisplayName("Restaurar versão de outra chave lança RecursoNaoEncontradoException")
    void restaurarVersaoDeOutraChaveLancaExcecao() {
        ConteudoSiteVersao versao = new ConteudoSiteVersao();
        versao.setChave("posts");
        versao.setValor("[]");
        when(repositoryPort.findVersaoById(5L)).thenReturn(Optional.of(versao));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.restaurarVersao("stats", 5L, "admin"));
    }

    @Test
    @DisplayName("Restaurar versão coloca o valor antigo como rascunho")
    void restaurarVersaoViraRascunho() {
        ConteudoSiteVersao versao = new ConteudoSiteVersao();
        versao.setChave("stats");
        versao.setValor("[2]");
        when(repositoryPort.findVersaoById(5L)).thenReturn(Optional.of(versao));
        when(repositoryPort.findByChave("stats")).thenReturn(Optional.empty());
        when(repositoryPort.save(any(ConteudoSite.class))).thenAnswer(i -> i.getArgument(0));

        ConteudoSite restaurado = service.restaurarVersao("stats", 5L, "admin");

        assertEquals("[2]", restaurado.getValorRascunho());
    }

    @Test
    @DisplayName("listarPublicados retorna apenas conteúdos com valorPublicado")
    void listarPublicadosRetornaSomentePublicados() {
        ConteudoSite pub = new ConteudoSite();
        pub.setChave("stats");
        pub.setValorPublicado("[1]");
        ConteudoSite rasc = new ConteudoSite();
        rasc.setChave("posts");
        rasc.setValorRascunho("[2]");
        when(repositoryPort.findAll()).thenReturn(List.of(pub, rasc));

        Map<String, String> resultado = service.listarPublicados();

        assertEquals(Map.of("stats", "[1]"), resultado);
    }
}
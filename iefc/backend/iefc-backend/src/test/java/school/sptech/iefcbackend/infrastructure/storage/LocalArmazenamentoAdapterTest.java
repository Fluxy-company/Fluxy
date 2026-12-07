package school.sptech.iefcbackend.infrastructure.storage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalArmazenamentoAdapterTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Salva, lê e remove arquivo em diretório local com segurança")
    void salvaLeERemove() throws Exception {
        LocalArmazenamentoAdapter adapter = new LocalArmazenamentoAdapter(tempDir.toString(), "http://localhost:8080");
        byte[] dados = "conteudo-teste".getBytes();

        adapter.salvar("documentos/abc.pdf", new ByteArrayInputStream(dados), dados.length, "application/pdf");

        var lido = adapter.obter("documentos/abc.pdf");
        assertEquals(dados.length, lido.tamanho());
        assertArrayEquals(dados, lido.conteudo().readAllBytes());
        lido.conteudo().close();

        assertEquals("http://localhost:8080/api/v1/conteudo-site/imagens/foto.png",
                adapter.urlPublica("site/foto.png"));

        adapter.remover("documentos/abc.pdf");
        assertThrows(RecursoNaoEncontradoException.class, () -> adapter.obter("documentos/abc.pdf"));
    }

    @Test
    @DisplayName("Bloqueia path traversal fora do diretório base")
    void bloqueiaPathTraversal() {
        LocalArmazenamentoAdapter adapter = new LocalArmazenamentoAdapter(tempDir.toString(), "http://localhost:8080");

        assertThrows(IllegalArgumentException.class, () ->
                adapter.salvar("../fora.txt", new ByteArrayInputStream(new byte[]{1}), 1, "text/plain"));
        assertThrows(IllegalArgumentException.class, () -> adapter.obter("../../etc/passwd"));
    }
}


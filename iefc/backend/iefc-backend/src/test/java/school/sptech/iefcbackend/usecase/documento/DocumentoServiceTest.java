package school.sptech.iefcbackend.usecase.documento;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.iefcbackend.domain.entity.Documento;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;
import school.sptech.iefcbackend.domain.port.DocumentoRepositoryPort;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceTest {

    @Mock
    private DocumentoRepositoryPort repositoryPort;

    @Mock
    private ArmazenamentoArquivoPort armazenamento;

    private DocumentoService service(long limite) {
        return new DocumentoService(repositoryPort, armazenamento, limite);
    }

    private static byte[] pdf() {
        return "%PDF-1.7\n...".getBytes();
    }

    @Test
    @DisplayName("Enviar PDF válido com título salva no armazenamento com UUID, sanitiza nome e grava metadados")
    void enviarPdfValido() {
        when(repositoryPort.save(any(Documento.class))).thenAnswer(i -> i.getArgument(0));

        Documento salvo = service(1024).enviar("../../relatorio.pdf", pdf(), "admin@iefc.org.br", "  Estatuto social  ");

        assertEquals("relatorio.pdf", salvo.getNomeOriginal());
        assertEquals("Estatuto social", salvo.getTitulo());
        assertTrue(salvo.getChaveS3().matches("documentos/[0-9a-f-]{36}\\.pdf"));
        assertEquals("application/pdf", salvo.getContentType());
        assertEquals("admin@iefc.org.br", salvo.getEnviadoPor());
        verify(armazenamento).salvar(eq(salvo.getChaveS3()), any(InputStream.class), eq((long) pdf().length), eq("application/pdf"));
        verify(repositoryPort).save(any(Documento.class));
    }

    @Test
    @DisplayName("Rejeita arquivo que não é PDF, DOC ou DOCX mesmo com extensão .pdf")
    void rejeitaArquivoFalso() {
        assertThrows(IllegalArgumentException.class,
                () -> service(1024).enviar("script.pdf", "<script>alert(1)</script>".getBytes(), "u"));
        verifyNoInteractions(armazenamento, repositoryPort);
    }

    @Test
    @DisplayName("Rejeita documento maior que o limite permitido")
    void rejeitaDocumentoGrande() {
        assertThrows(IllegalArgumentException.class,
                () -> service(5).enviar("grande.pdf", pdf(), "u"));
        verifyNoInteractions(armazenamento, repositoryPort);
    }

    @Test
    @DisplayName("Rejeita arquivo vazio")
    void rejeitaArquivoVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> service(1024).enviar("vazio.pdf", new byte[0], "u"));
    }

    @Test
    @DisplayName("Baixar documento inexistente lança RecursoNaoEncontradoException")
    void baixarInexistenteLancaExcecao() {
        when(repositoryPort.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service(1024).baixar(99L));
    }

    @Test
    @DisplayName("Baixar documento existente busca no armazenamento")
    void baixarExistente() {
        Documento doc = new Documento();
        doc.setId(1L);
        doc.setChaveS3("documentos/abc.pdf");
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(doc));
        when(armazenamento.obter("documentos/abc.pdf"))
                .thenReturn(new ArmazenamentoArquivoPort.ArquivoArmazenado(new ByteArrayInputStream(pdf()), 10, "application/pdf"));

        DocumentoService.DocumentoDownload download = service(1024).baixar(1L);

        assertEquals(doc, download.documento());
        assertEquals(10, download.arquivo().tamanho());
    }

    @Test
    @DisplayName("Excluir documento remove do S3 e do repositório")
    void excluirRemoveDoS3ERepositorio() {
        Documento doc = new Documento();
        doc.setId(1L);
        doc.setChaveS3("documentos/abc.pdf");
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(doc));

        service(1024).excluir(1L);

        verify(armazenamento).remover("documentos/abc.pdf");
        verify(repositoryPort).delete(doc);
    }
}


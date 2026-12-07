package school.sptech.iefcbackend.web.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import school.sptech.iefcbackend.domain.entity.Documento;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;
import school.sptech.iefcbackend.usecase.documento.DocumentoService;
import school.sptech.iefcbackend.web.dto.documento.DocumentoResponse;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentoControllerTest {

    @Mock
    private DocumentoService service;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private DocumentoController controller;

    private static Documento docExemplo() {
        Documento doc = new Documento();
        doc.setId(1L);
        doc.setNomeOriginal("ata.pdf");
        doc.setTitulo("ATA / Assembleia geral");
        doc.setChaveS3("documentos/uuid.pdf");
        doc.setContentType("application/pdf");
        doc.setTamanho(100L);
        doc.setEnviadoPor("admin@iefc.org.br");
        doc.setDataEnvio(LocalDateTime.now());
        return doc;
    }

    @Test
    @DisplayName("GET /documentos retorna lista de documentos")
    void listarRetorna200() {
        when(service.listar()).thenReturn(List.of(docExemplo()));

        ResponseEntity<List<DocumentoResponse>> response = controller.listar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("ata.pdf", response.getBody().get(0).nomeOriginal());
    }

    @Test
    @DisplayName("POST /documentos retorna 201 com documento salvo e título")
    void enviarRetorna201() throws Exception {
        byte[] bytes = "%PDF-1.7".getBytes();
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "ata.pdf", "application/pdf", bytes);
        when(authentication.getName()).thenReturn("admin@iefc.org.br");
        when(service.enviar("ata.pdf", bytes, "admin@iefc.org.br", "ATA / Assembleia geral")).thenReturn(docExemplo());

        ResponseEntity<DocumentoResponse> response = controller.enviar(arquivo, "ATA / Assembleia geral", authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("ata.pdf", response.getBody().nomeOriginal());
        assertEquals("ATA / Assembleia geral", response.getBody().titulo());
    }

    @Test
    @DisplayName("GET /documentos/{id}/download retorna attachment e nosniff")
    void baixarRetornaAttachment() {
        Documento doc = docExemplo();
        var arq = new ArmazenamentoArquivoPort.ArquivoArmazenado(
                new ByteArrayInputStream("ok".getBytes()), 2L, "application/pdf");
        when(service.baixar(1L)).thenReturn(new DocumentoService.DocumentoDownload(doc, arq));

        ResponseEntity<InputStreamResource> response = controller.baixar(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("attachment"));
        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
    }

    @Test
    @DisplayName("DELETE /documentos/{id} retorna 204")
    void excluirRetorna204() {
        doNothing().when(service).excluir(1L);

        ResponseEntity<Void> response = controller.excluir(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).excluir(1L);
    }
}


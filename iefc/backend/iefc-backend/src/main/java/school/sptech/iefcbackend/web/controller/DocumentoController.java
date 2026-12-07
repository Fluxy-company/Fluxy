package school.sptech.iefcbackend.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import school.sptech.iefcbackend.domain.entity.Documento;
import school.sptech.iefcbackend.usecase.documento.DocumentoService;
import school.sptech.iefcbackend.web.dto.documento.DocumentoResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/documentos")
@Tag(name = "Documentos", description = "Upload, listagem, download e exclusão de documentos")
public class DocumentoController {

    private final DocumentoService service;

    public DocumentoController(DocumentoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista documentos públicos de transparência")
    public ResponseEntity<List<DocumentoResponse>> listar() {
        return ResponseEntity.ok(service.listar().stream().map(DocumentoResponse::de).toList());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @Operation(summary = "Envia um documento (PDF, DOC ou DOCX até 20 MB)")
    public ResponseEntity<DocumentoResponse> enviar(@RequestParam("arquivo") MultipartFile arquivo,
                                                    @RequestParam(value = "titulo", required = false) String titulo,
                                                    Authentication authentication) throws IOException {
        Documento salvo = service.enviar(arquivo.getOriginalFilename(), arquivo.getBytes(), authentication.getName(), titulo);
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentoResponse.de(salvo));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Baixa um documento público de transparência")
    public ResponseEntity<InputStreamResource> baixar(@PathVariable Long id) {
        DocumentoService.DocumentoDownload download = service.baixar(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.documento().getNomeOriginal(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(download.documento().getContentType()))
                .contentLength(download.arquivo().tamanho())
                .body(new InputStreamResource(download.arquivo().conteudo()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    @Operation(summary = "Exclui um documento")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}


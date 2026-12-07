package school.sptech.iefcbackend.web.controller;

import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import school.sptech.iefcbackend.domain.entity.ConteudoSite;
import school.sptech.iefcbackend.usecase.conteudo.ConteudoSiteService;
import school.sptech.iefcbackend.usecase.conteudo.ImagemSiteService;
import school.sptech.iefcbackend.web.dto.conteudo.ConteudoSiteRequest;
import school.sptech.iefcbackend.web.dto.conteudo.ConteudoSiteResponse;
import school.sptech.iefcbackend.web.dto.conteudo.ConteudoSiteVersaoResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/conteudo-site")
public class ConteudoSiteController {

    private static final Pattern NOME_IMAGEM_VALIDO =
            Pattern.compile("^[0-9a-f-]{36}\\.(jpg|png|gif|webp)$");

    private final ConteudoSiteService service;
    private final ImagemSiteService imagemService;

    public ConteudoSiteController(ConteudoSiteService service, ImagemSiteService imagemService) {
        this.service = service;
        this.imagemService = imagemService;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> listarPublicados() {
        return ResponseEntity.ok(service.listarPublicados());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<List<ConteudoSiteResponse>> listarParaEdicao() {
        return ResponseEntity.ok(service.listarTodos().stream().map(ConteudoSiteResponse::de).toList());
    }

    @PutMapping("/{chave}/rascunho")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<ConteudoSiteResponse> salvarRascunho(@PathVariable String chave,
                                                               @Valid @RequestBody ConteudoSiteRequest request,
                                                               Authentication authentication) {
        return ResponseEntity.ok(ConteudoSiteResponse.de(
                service.salvarRascunho(chave, request.valor(), authentication.getName())));
    }

    @PostMapping("/{chave}/publicar")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<ConteudoSiteResponse> publicar(@PathVariable String chave, Authentication authentication) {
        return ResponseEntity.ok(ConteudoSiteResponse.de(service.publicar(chave, authentication.getName())));
    }

    @DeleteMapping("/{chave}/rascunho")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<ConteudoSiteResponse> descartarRascunho(@PathVariable String chave) {
        return ResponseEntity.ok(ConteudoSiteResponse.de(service.descartarRascunho(chave)));
    }

    @GetMapping("/{chave}/versoes")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<List<ConteudoSiteVersaoResponse>> listarVersoes(@PathVariable String chave) {
        return ResponseEntity.ok(service.listarVersoes(chave).stream().map(ConteudoSiteVersaoResponse::de).toList());
    }

    @PostMapping("/{chave}/versoes/{versaoId}/restaurar")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<ConteudoSiteResponse> restaurarVersao(@PathVariable String chave,
                                                                @PathVariable Long versaoId,
                                                                Authentication authentication) {
        return ResponseEntity.ok(ConteudoSiteResponse.de(
                service.restaurarVersao(chave, versaoId, authentication.getName())));
    }

    @PostMapping("/imagens")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> enviarImagem(@RequestParam("arquivo") MultipartFile arquivo)
            throws IOException {
        String url = imagemService.enviar(arquivo.getBytes());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url", url));
    }

    @GetMapping("/imagens/{nomeArquivo}")
    public ResponseEntity<InputStreamResource> obterImagem(@PathVariable String nomeArquivo) {
        if (!NOME_IMAGEM_VALIDO.matcher(nomeArquivo).matches()) {
            throw new IllegalArgumentException("Nome de imagem inválido");
        }
        var imagem = imagemService.obter(nomeArquivo);
        return ResponseEntity.ok()
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(imagem.contentType()))
                .contentLength(imagem.tamanho())
                .body(new InputStreamResource(imagem.conteudo()));
    }
}
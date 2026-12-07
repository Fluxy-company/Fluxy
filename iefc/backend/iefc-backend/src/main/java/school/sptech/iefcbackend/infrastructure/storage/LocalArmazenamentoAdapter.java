package school.sptech.iefcbackend.infrastructure.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
@ConditionalOnProperty(name = "app.storage.tipo", havingValue = "local", matchIfMissing = true)
public class LocalArmazenamentoAdapter implements ArmazenamentoArquivoPort {

    private final Path diretorioBase;
    private final String urlPublicaBase;

    public LocalArmazenamentoAdapter(
            @Value("${app.storage.local.diretorio:uploads}") String diretorio,
            @Value("${app.storage.local.public-url:http://localhost:8080}") String urlPublicaBase) {
        this.diretorioBase = Paths.get(diretorio).toAbsolutePath().normalize();
        this.urlPublicaBase = urlPublicaBase.replaceAll("/+$", "");
    }

    @Override
    public void salvar(String chave, InputStream conteudo, long tamanho, String contentType) {
        Path destino = resolverCaminhoSeguro(chave);
        try {
            Files.createDirectories(destino.getParent());
            Files.copy(conteudo, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar arquivo no armazenamento local", e);
        }
    }

    @Override
    public ArquivoArmazenado obter(String chave) {
        Path origem = resolverCaminhoSeguro(chave);
        if (!Files.exists(origem) || !Files.isRegularFile(origem)) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado");
        }
        try {
            long tamanho = Files.size(origem);
            String tipo = Files.probeContentType(origem);
            if (tipo == null) {
                tipo = "application/octet-stream";
            }
            return new ArquivoArmazenado(Files.newInputStream(origem), tamanho, tipo);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler arquivo do armazenamento local", e);
        }
    }

    @Override
    public void remover(String chave) {
        Path alvo = resolverCaminhoSeguro(chave);
        try {
            Files.deleteIfExists(alvo);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao remover arquivo do armazenamento local", e);
        }
    }

    @Override
    public String urlPublica(String chave) {
        String nome = Paths.get(chave).getFileName().toString();
        return urlPublicaBase + "/api/v1/conteudo-site/imagens/" + nome;
    }

    private Path resolverCaminhoSeguro(String chave) {
        if (chave == null || chave.isBlank()) {
            throw new IllegalArgumentException("Chave de arquivo inválida");
        }
        Path resolvido = diretorioBase.resolve(chave).normalize();
        if (!resolvido.startsWith(diretorioBase)) {
            throw new IllegalArgumentException("Caminho de arquivo inválido");
        }
        return resolvido;
    }
}


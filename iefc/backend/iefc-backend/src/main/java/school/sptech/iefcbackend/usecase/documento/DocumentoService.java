package school.sptech.iefcbackend.usecase.documento;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.iefcbackend.domain.entity.Documento;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;
import school.sptech.iefcbackend.domain.port.DocumentoRepositoryPort;
import school.sptech.iefcbackend.usecase.arquivo.DetectorTipoArquivo;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentoService {

    private static final String PREFIXO = "documentos/";

    private final DocumentoRepositoryPort repositoryPort;
    private final ArmazenamentoArquivoPort armazenamento;
    private final long tamanhoMaximo;

    public DocumentoService(DocumentoRepositoryPort repositoryPort,
                            ArmazenamentoArquivoPort armazenamento,
                            @Value("${app.storage.documento-max-bytes:20971520}") long tamanhoMaximo) {
        this.repositoryPort = repositoryPort;
        this.armazenamento = armazenamento;
        this.tamanhoMaximo = tamanhoMaximo;
    }

    public List<Documento> listar() {
        return repositoryPort.findAllOrdered();
    }

    @Transactional
    public Documento enviar(String nomeOriginal, byte[] conteudo, String usuario) {
        return enviar(nomeOriginal, conteudo, usuario, null);
    }

    @Transactional
    public Documento enviar(String nomeOriginal, byte[] conteudo, String usuario, String titulo) {
        if (conteudo == null || conteudo.length == 0) {
            throw new IllegalArgumentException("Arquivo vazio");
        }
        if (conteudo.length > tamanhoMaximo) {
            throw new IllegalArgumentException("O documento excede o limite de 20 MB");
        }

        String contentType = DetectorTipoArquivo.detectarDocumento(conteudo)
                .orElseThrow(() -> new IllegalArgumentException("Envie um documento PDF, DOC ou DOCX válido"));

        String extensao = DetectorTipoArquivo.extensaoDe(contentType);
        String nomeLimpo = sanitizarNome(nomeOriginal, extensao);
        String tituloLimpo = sanitizarTitulo(titulo);
        String chaveS3 = PREFIXO + UUID.randomUUID() + "." + extensao;

        armazenamento.salvar(chaveS3, new ByteArrayInputStream(conteudo), conteudo.length, contentType);

        Documento documento = new Documento();
        documento.setNomeOriginal(nomeLimpo);
        documento.setTitulo(tituloLimpo);
        documento.setChaveS3(chaveS3);
        documento.setContentType(contentType);
        documento.setTamanho((long) conteudo.length);
        documento.setEnviadoPor(usuario);
        documento.setDataEnvio(LocalDateTime.now());
        return repositoryPort.save(documento);
    }

    public DocumentoDownload baixar(Long id) {
        Documento documento = buscarPorId(id);
        ArmazenamentoArquivoPort.ArquivoArmazenado arquivo = armazenamento.obter(documento.getChaveS3());
        return new DocumentoDownload(documento, arquivo);
    }

    @Transactional
    public void excluir(Long id) {
        Documento documento = buscarPorId(id);
        armazenamento.remover(documento.getChaveS3());
        repositoryPort.delete(documento);
    }

    private Documento buscarPorId(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Documento não encontrado"));
    }

    private String sanitizarNome(String nomeOriginal, String extensao) {
        if (nomeOriginal == null || nomeOriginal.isBlank()) {
            return "documento." + extensao;
        }
        String apenasNome = nomeOriginal.replace('\\', '/');
        int ultimaBarra = apenasNome.lastIndexOf('/');
        if (ultimaBarra >= 0) {
            apenasNome = apenasNome.substring(ultimaBarra + 1);
        }
        apenasNome = apenasNome.replaceAll("[\\p{Cntrl}\"\\\\]", "").trim();
        if (apenasNome.isBlank() || apenasNome.equals(".") || apenasNome.equals("..")) {
            return "documento." + extensao;
        }
        if (apenasNome.length() > 255) {
            apenasNome = apenasNome.substring(0, 255);
        }
        return apenasNome;
    }

    private String sanitizarTitulo(String titulo) {
        if (titulo == null) {
            return null;
        }
        String limpo = titulo.replaceAll("[\\p{Cntrl}]", "").trim();
        if (limpo.isEmpty()) {
            return null;
        }
        return limpo.length() > 255 ? limpo.substring(0, 255) : limpo;
    }

    public record DocumentoDownload(Documento documento, ArmazenamentoArquivoPort.ArquivoArmazenado arquivo) {
    }
}


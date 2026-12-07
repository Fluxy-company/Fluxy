package school.sptech.iefcbackend.usecase.conteudo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;
import school.sptech.iefcbackend.usecase.arquivo.DetectorTipoArquivo;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
public class ImagemSiteService {

    private static final String PREFIXO = "site/";

    private final ArmazenamentoArquivoPort armazenamento;
    private final long tamanhoMaximo;

    public ImagemSiteService(ArmazenamentoArquivoPort armazenamento,
                             @Value("${app.storage.imagem-max-bytes:5242880}") long tamanhoMaximo) {
        this.armazenamento = armazenamento;
        this.tamanhoMaximo = tamanhoMaximo;
    }

    public String enviar(byte[] conteudo) {
        if (conteudo == null || conteudo.length == 0) {
            throw new IllegalArgumentException("Arquivo vazio");
        }
        if (conteudo.length > tamanhoMaximo) {
            throw new IllegalArgumentException("Imagem maior que o limite permitido");
        }
        String tipo = DetectorTipoArquivo.detectarImagem(conteudo)
                .orElseThrow(() -> new IllegalArgumentException("Envie uma imagem JPG, PNG, GIF ou WEBP"));

        String chave = PREFIXO + UUID.randomUUID() + "." + DetectorTipoArquivo.extensaoDe(tipo);
        armazenamento.salvar(chave, new ByteArrayInputStream(conteudo), conteudo.length, tipo);
        return armazenamento.urlPublica(chave);
    }

    public ArmazenamentoArquivoPort.ArquivoArmazenado obter(String nomeArquivo) {
        return armazenamento.obter(PREFIXO + nomeArquivo);
    }
}
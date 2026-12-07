package school.sptech.iefcbackend.domain.port;

import java.io.InputStream;

public interface ArmazenamentoArquivoPort {

    void salvar(String chave, InputStream conteudo, long tamanho, String contentType);

    ArquivoArmazenado obter(String chave);

    void remover(String chave);

    String urlPublica(String chave);

    record ArquivoArmazenado(InputStream conteudo, long tamanho, String contentType) {
    }
}

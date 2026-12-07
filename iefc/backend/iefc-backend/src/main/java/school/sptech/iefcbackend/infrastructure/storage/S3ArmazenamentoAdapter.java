package school.sptech.iefcbackend.infrastructure.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ArmazenamentoArquivoPort;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.net.URI;

@Component
@ConditionalOnProperty(name = "app.storage.tipo", havingValue = "s3")
public class S3ArmazenamentoAdapter implements ArmazenamentoArquivoPort {

    private final String bucket;
    private final String regiao;
    private final String endpoint;
    private final String accessKey;
    private final String secretKey;
    private final String urlPublicaBase;

    private volatile S3Client client;

    public S3ArmazenamentoAdapter(@Value("${app.storage.s3.bucket}") String bucket,
                                  @Value("${app.storage.s3.region}") String regiao,
                                  @Value("${app.storage.s3.endpoint:}") String endpoint,
                                  @Value("${app.storage.s3.access-key:}") String accessKey,
                                  @Value("${app.storage.s3.secret-key:}") String secretKey,
                                  @Value("${app.storage.s3.public-url:}") String urlPublicaBase) {
        this.bucket = bucket;
        this.regiao = regiao;
        this.endpoint = endpoint;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.urlPublicaBase = urlPublicaBase;
    }

    @Override
    public void salvar(String chave, InputStream conteudo, long tamanho, String contentType) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(chave)
                .contentType(contentType)
                .build();
        s3().putObject(request, RequestBody.fromInputStream(conteudo, tamanho));
    }

    @Override
    public ArquivoArmazenado obter(String chave) {
        try {
            ResponseInputStream<GetObjectResponse> resposta = s3().getObject(
                    GetObjectRequest.builder().bucket(bucket).key(chave).build());
            GetObjectResponse meta = resposta.response();
            return new ArquivoArmazenado(resposta, meta.contentLength(), meta.contentType());
        } catch (NoSuchKeyException e) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado");
        }
    }

    @Override
    public void remover(String chave) {
        s3().deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(chave).build());
    }

    @Override
    public String urlPublica(String chave) {
        String base = urlPublicaBase.isBlank() ? endpoint + "/" + bucket : urlPublicaBase;
        return base.replaceAll("/+$", "") + "/" + chave;
    }

    private S3Client s3() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    client = construirClient();
                }
            }
        }
        return client;
    }

    private S3Client construirClient() {
        AwsCredentialsProvider credenciais = accessKey.isBlank() || secretKey.isBlank()
                ? DefaultCredentialsProvider.builder().build()
                : StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));

        var builder = S3Client.builder()
                .region(Region.of(regiao))
                .credentialsProvider(credenciais);

        if (!endpoint.isBlank()) {
            builder.endpointOverride(URI.create(endpoint))
                    .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
        }
        return builder.build();
    }
}
package school.sptech.iefcbackend.infrastructure.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimitService {

    public enum TipoLimite {
        ESTRITO("rl:strict:", 10),
        LEITURA("rl:read:", 60),
        PUBLICO("rl:public:", 120);

        private final String prefixo;
        private final long limitePorMinuto;

        TipoLimite(String prefixo, long limitePorMinuto) {
            this.prefixo = prefixo;
            this.limitePorMinuto = limitePorMinuto;
        }

        public String prefixar(String chave) {
            return prefixo + chave;
        }

        public long getLimitePorMinuto() {
            return limitePorMinuto;
        }
    }

    private final LettuceBasedProxyManager<String> proxyManager;

    public RateLimitService(LettuceBasedProxyManager<String> proxyManager) {
        this.proxyManager = proxyManager;
    }

    public Bucket resolveBucket(String key) {
        return resolveBucket(key, TipoLimite.ESTRITO);
    }

    public Bucket resolveBucket(String key, TipoLimite tipo) {
        BucketConfiguration configuration = BucketConfiguration.builder()
                .addLimit(Bandwidth.simple(tipo.getLimitePorMinuto(), Duration.ofMinutes(1)))
                .build();

        return proxyManager.getProxy(tipo.prefixar(key), () -> configuration);
    }
}

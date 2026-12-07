package school.sptech.iefcbackend.infrastructure.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import school.sptech.iefcbackend.infrastructure.ratelimit.RateLimitService.TipoLimite;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitInterceptorTest {

    @Mock
    private RateLimitService rateLimitService;

    @InjectMocks
    private RateLimitInterceptor interceptor;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("OPTIONS e leituras públicas de conteúdo/imagens não consomem rate limit")
    void preflightELeituraPublicaDeConteudoSaoLiberadas() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(new MockHttpServletRequest("OPTIONS", "/api/v1/login"), response, new Object()));
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/v1/conteudo-site"), response, new Object()));
        assertTrue(interceptor.preHandle(
                new MockHttpServletRequest("GET", "/api/v1/conteudo-site/imagens/123e4567-e89b-12d3-a456-426614174000.png"),
                response, new Object()));

        verifyNoInteractions(rateLimitService);
    }

    @Test
    @DisplayName("POST /login e escritas usam limite ESTRITO e leituras autenticadas usam limite LEITURA")
    void classificaRotasPorTipoDeLimite() throws Exception {
        Bucket bucket = Bucket.builder()
                .addLimit(Bandwidth.simple(10, Duration.ofMinutes(1)))
                .build();
        when(rateLimitService.resolveBucket(eq("ip:127.0.0.1"), any(TipoLimite.class))).thenReturn(bucket);

        MockHttpServletRequest loginReq = new MockHttpServletRequest("POST", "/api/v1/login");
        loginReq.setRemoteAddr("127.0.0.1");
        assertTrue(interceptor.preHandle(loginReq, new MockHttpServletResponse(), new Object()));
        verify(rateLimitService).resolveBucket("ip:127.0.0.1", TipoLimite.ESTRITO);

        MockHttpServletRequest eventosReq = new MockHttpServletRequest("GET", "/api/v1/eventos");
        eventosReq.setRemoteAddr("127.0.0.1");
        assertTrue(interceptor.preHandle(eventosReq, new MockHttpServletResponse(), new Object()));
        verify(rateLimitService).resolveBucket("ip:127.0.0.1", TipoLimite.LEITURA);

        MockHttpServletRequest eventosPubReq = new MockHttpServletRequest("GET", "/api/v1/eventos/publicos");
        eventosPubReq.setRemoteAddr("127.0.0.1");
        assertTrue(interceptor.preHandle(eventosPubReq, new MockHttpServletResponse(), new Object()));
        verify(rateLimitService).resolveBucket("ip:127.0.0.1", TipoLimite.PUBLICO);

        MockHttpServletRequest docsReq = new MockHttpServletRequest("GET", "/api/v1/documentos");
        docsReq.setRemoteAddr("127.0.0.1");
        assertTrue(interceptor.preHandle(docsReq, new MockHttpServletResponse(), new Object()));

        MockHttpServletRequest docDownloadReq = new MockHttpServletRequest("GET", "/api/v1/documentos/1/download");
        docDownloadReq.setRemoteAddr("127.0.0.1");
        assertTrue(interceptor.preHandle(docDownloadReq, new MockHttpServletResponse(), new Object()));
        verify(rateLimitService, times(3)).resolveBucket("ip:127.0.0.1", TipoLimite.PUBLICO);
    }

    @Test
    @DisplayName("Retorna HTTP 429 quando o bucket esgota")
    void retorna429QuandoSemTokens() throws Exception {
        Bucket bucket = Bucket.builder()
                .addLimit(Bandwidth.simple(1, Duration.ofMinutes(1)))
                .build();
        when(rateLimitService.resolveBucket("ip:127.0.0.1", TipoLimite.ESTRITO)).thenReturn(bucket);

        MockHttpServletRequest req1 = new MockHttpServletRequest("POST", "/api/v1/login");
        req1.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse res1 = new MockHttpServletResponse();
        assertTrue(interceptor.preHandle(req1, res1, new Object()));
        assertEquals(200, res1.getStatus());

        MockHttpServletRequest req2 = new MockHttpServletRequest("POST", "/api/v1/login");
        req2.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(req2, res2, new Object()));
        assertEquals(429, res2.getStatus());
        assertEquals("Too many requests. Please try again later.", res2.getContentAsString());
    }
}


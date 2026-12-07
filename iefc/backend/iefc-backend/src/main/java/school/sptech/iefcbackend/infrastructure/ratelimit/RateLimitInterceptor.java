package school.sptech.iefcbackend.infrastructure.ratelimit;

import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import school.sptech.iefcbackend.infrastructure.ratelimit.RateLimitService.TipoLimite;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;

    public RateLimitInterceptor(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod()) || ehLeituraPublicaLivre(request)) {
            return true;
        }

        TipoLimite tipo = classificarRequisicao(request);
        String key = resolveKey(request);

        Bucket bucket = rateLimitService.resolveBucket(key, tipo);

        if (bucket.tryConsume(1)) {
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(bucket.getAvailableTokens()));
            return true;
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Too many requests. Please try again later.");
            return false;
        }
    }

    boolean ehLeituraPublicaLivre(HttpServletRequest request) {
        if (!HttpMethod.GET.matches(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        return "/api/v1/conteudo-site".equals(uri)
                || uri.startsWith("/api/v1/conteudo-site/imagens/");
    }

    TipoLimite classificarRequisicao(HttpServletRequest request) {
        if (!HttpMethod.GET.matches(request.getMethod())) {
            return TipoLimite.ESTRITO;
        }
        String uri = request.getRequestURI();
        if ("/api/v1/eventos/publicos".equals(uri)
                || "/api/v1/documentos".equals(uri)
                || (uri.startsWith("/api/v1/documentos/") && uri.endsWith("/download"))) {
            return TipoLimite.PUBLICO;
        }
        return TipoLimite.LEITURA;
    }

    private String resolveKey(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Jwt jwt) {
            return "user:" + jwt.getSubject();
        }

        // Fallback: sem autenticação -> limita por IP
        String forwardedFor = request.getHeader("X-Forwarded-For");
        String ip = (forwardedFor != null) ? forwardedFor : request.getRemoteAddr();
        return "ip:" + ip;
    }
}


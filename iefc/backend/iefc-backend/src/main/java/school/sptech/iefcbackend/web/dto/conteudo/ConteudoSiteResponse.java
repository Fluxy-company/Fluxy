package school.sptech.iefcbackend.web.dto.conteudo;

import school.sptech.iefcbackend.domain.entity.ConteudoSite;

import java.time.LocalDateTime;

public record ConteudoSiteResponse(
        String chave,
        String valorPublicado,
        String valorRascunho,
        LocalDateTime atualizadoEm,
        String atualizadoPor
) {
    public static ConteudoSiteResponse de(ConteudoSite c) {
        return new ConteudoSiteResponse(c.getChave(), c.getValorPublicado(), c.getValorRascunho(),
                c.getAtualizadoEm(), c.getAtualizadoPor());
    }
}
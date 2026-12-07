package school.sptech.iefcbackend.web.dto.conteudo;

import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;

import java.time.LocalDateTime;

public record ConteudoSiteVersaoResponse(Long id, String valor, LocalDateTime publicadoEm, String publicadoPor) {

    public static ConteudoSiteVersaoResponse de(ConteudoSiteVersao v) {
        return new ConteudoSiteVersaoResponse(v.getId(), v.getValor(), v.getPublicadoEm(), v.getPublicadoPor());
    }
}
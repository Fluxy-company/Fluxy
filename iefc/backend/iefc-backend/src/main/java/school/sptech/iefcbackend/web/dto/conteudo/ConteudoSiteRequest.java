package school.sptech.iefcbackend.web.dto.conteudo;

import jakarta.validation.constraints.NotBlank;

public record ConteudoSiteRequest(@NotBlank String valor) {
}
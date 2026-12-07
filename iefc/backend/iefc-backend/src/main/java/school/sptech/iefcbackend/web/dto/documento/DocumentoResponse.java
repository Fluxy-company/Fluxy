package school.sptech.iefcbackend.web.dto.documento;

import school.sptech.iefcbackend.domain.entity.Documento;

import java.time.LocalDateTime;

public record DocumentoResponse(
        Long id,
        String nomeOriginal,
        String titulo,
        String contentType,
        Long tamanho,
        String enviadoPor,
        LocalDateTime dataEnvio
) {
    public static DocumentoResponse de(Documento d) {
        return new DocumentoResponse(
                d.getId(),
                d.getNomeOriginal(),
                d.getTitulo(),
                d.getContentType(),
                d.getTamanho(),
                d.getEnviadoPor(),
                d.getDataEnvio()
        );
    }
}


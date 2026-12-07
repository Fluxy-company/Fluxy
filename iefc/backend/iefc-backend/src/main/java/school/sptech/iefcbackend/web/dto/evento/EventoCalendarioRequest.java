package school.sptech.iefcbackend.web.dto.evento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import school.sptech.iefcbackend.domain.entity.Eventos;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoCalendarioRequest(
        @NotBlank(message = "Título é obrigatório")
        String titulo,
        String descricao,
        @NotNull(message = "Data de início é obrigatória")
        LocalDate data,
        LocalDate dataFim,
        LocalTime horaInicio,
        LocalTime horaFim,
        String local,
        String categoria,
        Boolean publico,
        Eventos.StatusEventos status
) {
}


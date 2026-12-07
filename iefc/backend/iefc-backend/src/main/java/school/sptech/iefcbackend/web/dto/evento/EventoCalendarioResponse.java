package school.sptech.iefcbackend.web.dto.evento;

import school.sptech.iefcbackend.domain.entity.Eventos;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoCalendarioResponse(
        Long id,
        String titulo,
        String descricao,
        LocalDate data,
        LocalDate dataFim,
        LocalTime horaInicio,
        LocalTime horaFim,
        String local,
        String categoria,
        boolean publico,
        Eventos.StatusEventos status
) {
    public static EventoCalendarioResponse de(Eventos e) {
        return new EventoCalendarioResponse(
                e.getId(),
                e.getTitulo(),
                e.getDescricao(),
                e.getData(),
                e.getDataFim(),
                e.getHoraInicio(),
                e.getHoraFim(),
                e.getLocal(),
                e.getCategoria(),
                Boolean.TRUE.equals(e.getPublico()),
                e.getStatus()
        );
    }
}


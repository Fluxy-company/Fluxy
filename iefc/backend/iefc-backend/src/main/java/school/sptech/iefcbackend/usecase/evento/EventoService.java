package school.sptech.iefcbackend.usecase.evento;

import org.springframework.stereotype.Service;
import school.sptech.iefcbackend.domain.entity.Eventos;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.EventoRepositoryPort;
import school.sptech.iefcbackend.web.dto.evento.EventoCalendarioRequest;

import java.time.LocalDate;
import java.util.List;

@Service
public class EventoService {

    private final EventoRepositoryPort eventoRepositoryPort;

    public EventoService(EventoRepositoryPort eventoRepositoryPort) {
        this.eventoRepositoryPort = eventoRepositoryPort;
    }

    public Eventos criarEvento(Eventos evento) {
        if (evento.getEmpresa() == null || evento.getEmpresa().getId() == null) {
            throw new RecursoNaoEncontradoException("Empresa não informada ou inválida");
        }
        return eventoRepositoryPort.save(evento);
    }

    public List<Eventos> buscarTodos() {
        return eventoRepositoryPort.findAll();
    }

    public List<Eventos> listarCalendario(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null) {
            if (fim.isBefore(inicio)) {
                throw new IllegalArgumentException("Data final não pode ser anterior à data inicial");
            }
            return eventoRepositoryPort.findByPeriodo(inicio, fim);
        }
        return eventoRepositoryPort.findAllOrdered();
    }

    public List<Eventos> listarPublicos() {
        return eventoRepositoryPort.findPublicos(Eventos.StatusEventos.CANCELADO);
    }

    public Eventos criarCalendario(EventoCalendarioRequest request) {
        validarDatasEHorarios(request);
        Eventos evento = new Eventos();
        aplicarDadosCalendario(evento, request);
        return eventoRepositoryPort.save(evento);
    }

    public Eventos atualizarCalendario(Long id, EventoCalendarioRequest request) {
        validarDatasEHorarios(request);
        Eventos evento = eventoRepositoryPort.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum evento encontrado com esse id"));
        aplicarDadosCalendario(evento, request);
        return eventoRepositoryPort.save(evento);
    }

    private void validarDatasEHorarios(EventoCalendarioRequest request) {
        if (request.dataFim() != null && request.dataFim().isBefore(request.data())) {
            throw new IllegalArgumentException("Data de término não pode ser anterior à data de início");
        }
        boolean mesmoDia = request.dataFim() == null || request.dataFim().equals(request.data());
        if (mesmoDia && request.horaInicio() != null && request.horaFim() != null
                && request.horaFim().isBefore(request.horaInicio())) {
            throw new IllegalArgumentException("Hora de término não pode ser anterior à hora de início");
        }
    }

    private void aplicarDadosCalendario(Eventos evento, EventoCalendarioRequest request) {
        evento.setTitulo(request.titulo().trim());
        evento.setDescricao(request.descricao() != null ? request.descricao().trim() : null);
        evento.setData(request.data());
        evento.setDataFim(request.dataFim() != null ? request.dataFim() : request.data());
        evento.setHoraInicio(request.horaInicio());
        evento.setHoraFim(request.horaFim());
        evento.setLocal(request.local() != null && !request.local().isBlank() ? request.local().trim() : null);
        evento.setCategoria(request.categoria() != null && !request.categoria().isBlank() ? request.categoria().trim() : null);
        evento.setPublico(Boolean.TRUE.equals(request.publico()));
        evento.setStatus(request.status() != null ? request.status() : Eventos.StatusEventos.ATIVO);
    }

    public List<Eventos> buscarEventoPelaData(LocalDate data) {
        List<Eventos> eventos = eventoRepositoryPort.findByData(data);

        if (eventos.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhum evento nessa data");
        }
        return eventos;
    }

    public List<Eventos> buscarEventoPeloStatus(String status) {
        Eventos.StatusEventos statusEnum;
        try {
            statusEnum = Eventos.StatusEventos.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status inválido: " + status);
        }
        List<Eventos> eventos = eventoRepositoryPort.findByStatus(statusEnum);
        if (eventos.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhum evetno com esse status");
        }
        return eventos;
    }

    public Eventos atualizarPorId(Long id, Eventos evento) {
        Eventos eventoEntity = eventoRepositoryPort.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("nenhum evento encontrado com esse id"));
        eventoEntity.setTitulo(evento.getTitulo());
        eventoEntity.setDescricao(evento.getDescricao());
        eventoEntity.setStatus(evento.getStatus());
        eventoEntity.setData(evento.getData());
        eventoEntity.setDataFim(evento.getDataFim());
        eventoEntity.setHoraInicio(evento.getHoraInicio());
        eventoEntity.setHoraFim(evento.getHoraFim());
        eventoEntity.setLocal(evento.getLocal());
        eventoEntity.setCategoria(evento.getCategoria());
        eventoEntity.setPublico(evento.getPublico());

        return eventoRepositoryPort.save(eventoEntity);
    }

    public void deletarPorId(Long id) {
        Eventos evento = eventoRepositoryPort.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum event encontrado com esse id"));
        eventoRepositoryPort.delete(evento);
    }
}

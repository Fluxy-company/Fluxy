package school.sptech.iefcbackend.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.iefcbackend.domain.entity.Eventos;

import java.time.LocalDate;
import java.util.List;

public interface EventoJpaRepository extends JpaRepository<Eventos, Long> {

    List<Eventos> findByData(LocalDate data);

    List<Eventos> findByStatus(Eventos.StatusEventos status);

    List<Eventos> findAllByOrderByDataAscHoraInicioAsc();

    @Query("SELECT e FROM tb_eventos e WHERE COALESCE(e.dataFim, e.data) >= :inicio AND e.data <= :fim ORDER BY e.data ASC, e.horaInicio ASC")
    List<Eventos> findByPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    List<Eventos> findByPublicoTrueAndStatusNotOrderByDataAscHoraInicioAsc(Eventos.StatusEventos status);
}

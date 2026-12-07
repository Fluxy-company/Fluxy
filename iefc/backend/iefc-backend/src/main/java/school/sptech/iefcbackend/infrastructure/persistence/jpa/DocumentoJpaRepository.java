package school.sptech.iefcbackend.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import school.sptech.iefcbackend.domain.entity.Documento;

import java.util.List;

public interface DocumentoJpaRepository extends JpaRepository<Documento, Long> {

    List<Documento> findAllByOrderByDataEnvioDesc();
}


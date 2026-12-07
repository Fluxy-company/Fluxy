package school.sptech.iefcbackend.domain.port;

import school.sptech.iefcbackend.domain.entity.Documento;

import java.util.List;
import java.util.Optional;

public interface DocumentoRepositoryPort {

    List<Documento> findAllOrdered();

    Optional<Documento> findById(Long id);

    Documento save(Documento documento);

    void delete(Documento documento);
}


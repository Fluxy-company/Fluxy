package school.sptech.iefcbackend.infrastructure.persistence.adapter;

import org.springframework.stereotype.Component;
import school.sptech.iefcbackend.domain.entity.Documento;
import school.sptech.iefcbackend.domain.port.DocumentoRepositoryPort;
import school.sptech.iefcbackend.infrastructure.persistence.jpa.DocumentoJpaRepository;

import java.util.List;
import java.util.Optional;

@Component
public class DocumentoRepositoryAdapter implements DocumentoRepositoryPort {

    private final DocumentoJpaRepository jpaRepository;

    public DocumentoRepositoryAdapter(DocumentoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Documento> findAllOrdered() {
        return jpaRepository.findAllByOrderByDataEnvioDesc();
    }

    @Override
    public Optional<Documento> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Documento save(Documento documento) {
        return jpaRepository.save(documento);
    }

    @Override
    public void delete(Documento documento) {
        jpaRepository.delete(documento);
    }
}


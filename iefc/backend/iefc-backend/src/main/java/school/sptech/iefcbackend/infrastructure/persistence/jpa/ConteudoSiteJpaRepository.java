package school.sptech.iefcbackend.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import school.sptech.iefcbackend.domain.entity.ConteudoSite;

import java.util.Optional;

public interface ConteudoSiteJpaRepository extends JpaRepository<ConteudoSite, Long> {

    Optional<ConteudoSite> findByChave(String chave);
}

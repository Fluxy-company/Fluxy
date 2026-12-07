package school.sptech.iefcbackend.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;

import java.util.List;

public interface ConteudoSiteVersaoJpaRepository extends JpaRepository<ConteudoSiteVersao, Long> {

    List<ConteudoSiteVersao> findTop20ByChaveOrderByPublicadoEmDesc(String chave);
}

package school.sptech.iefcbackend.infrastructure.persistence.adapter;

import org.springframework.stereotype.Component;
import school.sptech.iefcbackend.domain.entity.ConteudoSite;
import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;
import school.sptech.iefcbackend.domain.port.ConteudoSiteRepositoryPort;
import school.sptech.iefcbackend.infrastructure.persistence.jpa.ConteudoSiteJpaRepository;
import school.sptech.iefcbackend.infrastructure.persistence.jpa.ConteudoSiteVersaoJpaRepository;

import java.util.List;
import java.util.Optional;

@Component
public class ConteudoSiteRepositoryAdapter implements ConteudoSiteRepositoryPort {

    private final ConteudoSiteJpaRepository jpaRepository;
    private final ConteudoSiteVersaoJpaRepository versaoJpaRepository;

    public ConteudoSiteRepositoryAdapter(ConteudoSiteJpaRepository jpaRepository,
                                         ConteudoSiteVersaoJpaRepository versaoJpaRepository) {
        this.jpaRepository = jpaRepository;
        this.versaoJpaRepository = versaoJpaRepository;
    }

    @Override
    public List<ConteudoSite> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<ConteudoSite> findByChave(String chave) {
        return jpaRepository.findByChave(chave);
    }

    @Override
    public ConteudoSite save(ConteudoSite conteudo) {
        return jpaRepository.save(conteudo);
    }

    @Override
    public ConteudoSiteVersao saveVersao(ConteudoSiteVersao versao) {
        return versaoJpaRepository.save(versao);
    }

    @Override
    public List<ConteudoSiteVersao> findVersoesByChave(String chave) {
        return versaoJpaRepository.findTop20ByChaveOrderByPublicadoEmDesc(chave);
    }

    @Override
    public Optional<ConteudoSiteVersao> findVersaoById(Long id) {
        return versaoJpaRepository.findById(id);
    }
}

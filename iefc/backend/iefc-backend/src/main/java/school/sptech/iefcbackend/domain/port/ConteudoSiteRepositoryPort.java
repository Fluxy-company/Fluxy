package school.sptech.iefcbackend.domain.port;

import school.sptech.iefcbackend.domain.entity.ConteudoSite;
import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;

import java.util.List;
import java.util.Optional;

public interface ConteudoSiteRepositoryPort {

    List<ConteudoSite> findAll();

    Optional<ConteudoSite> findByChave(String chave);

    ConteudoSite save(ConteudoSite conteudo);

    ConteudoSiteVersao saveVersao(ConteudoSiteVersao versao);

    List<ConteudoSiteVersao> findVersoesByChave(String chave);

    Optional<ConteudoSiteVersao> findVersaoById(Long id);
}

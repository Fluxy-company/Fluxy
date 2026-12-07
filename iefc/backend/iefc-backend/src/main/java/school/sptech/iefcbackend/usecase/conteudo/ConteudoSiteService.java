package school.sptech.iefcbackend.usecase.conteudo;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.iefcbackend.domain.entity.ConteudoSite;
import school.sptech.iefcbackend.domain.entity.ConteudoSiteVersao;
import school.sptech.iefcbackend.domain.exception.RecursoNaoEncontradoException;
import school.sptech.iefcbackend.domain.port.ConteudoSiteRepositoryPort;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ConteudoSiteService {

    private static final Pattern CHAVE_VALIDA = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_-]{0,99}$");
    private static final int TAMANHO_MAXIMO_VALOR = 200_000;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final ConteudoSiteRepositoryPort repositoryPort;

    public ConteudoSiteService(ConteudoSiteRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    public List<ConteudoSite> listarTodos() {
        return repositoryPort.findAll();
    }

    @Cacheable("conteudoSitePublico")
    public Map<String, String> listarPublicados() {
        Map<String, String> publicados = new LinkedHashMap<>();
        for (ConteudoSite c : repositoryPort.findAll()) {
            if (c.getValorPublicado() != null) {
                publicados.put(c.getChave(), c.getValorPublicado());
            }
        }
        return publicados;
    }

    @Transactional
    public ConteudoSite salvarRascunho(String chave, String valor, String usuario) {
        validarChave(chave);
        validarValor(valor);

        ConteudoSite conteudo = repositoryPort.findByChave(chave).orElseGet(() -> {
            ConteudoSite novo = new ConteudoSite();
            novo.setChave(chave);
            return novo;
        });
        conteudo.setValorRascunho(valor);
        conteudo.setAtualizadoEm(LocalDateTime.now());
        conteudo.setAtualizadoPor(usuario);
        return repositoryPort.save(conteudo);
    }

    @Transactional
    @CacheEvict(value = "conteudoSitePublico", allEntries = true)
    public ConteudoSite publicar(String chave, String usuario) {
        ConteudoSite conteudo = buscarPorChave(chave);
        if (conteudo.getValorRascunho() == null) {
            throw new IllegalStateException("Não há rascunho para publicar");
        }

        ConteudoSiteVersao versao = new ConteudoSiteVersao();
        versao.setChave(chave);
        versao.setValor(conteudo.getValorRascunho());
        versao.setPublicadoEm(LocalDateTime.now());
        versao.setPublicadoPor(usuario);
        repositoryPort.saveVersao(versao);

        conteudo.setValorPublicado(conteudo.getValorRascunho());
        conteudo.setValorRascunho(null);
        conteudo.setAtualizadoEm(versao.getPublicadoEm());
        conteudo.setAtualizadoPor(usuario);
        return repositoryPort.save(conteudo);
    }

    @Transactional
    public ConteudoSite descartarRascunho(String chave) {
        ConteudoSite conteudo = buscarPorChave(chave);
        conteudo.setValorRascunho(null);
        return repositoryPort.save(conteudo);
    }

    public List<ConteudoSiteVersao> listarVersoes(String chave) {
        validarChave(chave);
        return repositoryPort.findVersoesByChave(chave);
    }

    @Transactional
    public ConteudoSite restaurarVersao(String chave, Long versaoId, String usuario) {
        validarChave(chave);
        ConteudoSiteVersao versao = repositoryPort.findVersaoById(versaoId)
                .filter(v -> v.getChave().equals(chave))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Versão não encontrada"));
        return salvarRascunho(chave, versao.getValor(), usuario);
    }

    private ConteudoSite buscarPorChave(String chave) {
        validarChave(chave);
        return repositoryPort.findByChave(chave)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conteúdo não encontrado"));
    }

    private void validarChave(String chave) {
        if (chave == null || !CHAVE_VALIDA.matcher(chave).matches()) {
            throw new IllegalArgumentException("Chave de conteúdo inválida");
        }
    }

    private void validarValor(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O conteúdo não pode ser vazio");
        }
        if (valor.length() > TAMANHO_MAXIMO_VALOR) {
            throw new IllegalArgumentException("O conteúdo excede o tamanho máximo permitido");
        }
        try {
            JSON.readTree(valor);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("O conteúdo não é um JSON válido");
        }
    }
}
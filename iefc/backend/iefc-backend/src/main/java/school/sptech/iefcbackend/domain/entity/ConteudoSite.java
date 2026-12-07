package school.sptech.iefcbackend.domain.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "tb_conteudo_site")
public class ConteudoSite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conteudo_site_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String chave;

    @Column(columnDefinition = "TEXT")
    private String valorPublicado;

    @Column(columnDefinition = "TEXT")
    private String valorRascunho;

    @Column
    private LocalDateTime atualizadoEm;

    @Column(length = 255)
    private String atualizadoPor;

    public ConteudoSite() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public String getValorPublicado() {
        return valorPublicado;
    }

    public void setValorPublicado(String valorPublicado) {
        this.valorPublicado = valorPublicado;
    }

    public String getValorRascunho() {
        return valorRascunho;
    }

    public void setValorRascunho(String valorRascunho) {
        this.valorRascunho = valorRascunho;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public String getAtualizadoPor() {
        return atualizadoPor;
    }

    public void setAtualizadoPor(String atualizadoPor) {
        this.atualizadoPor = atualizadoPor;
    }
}

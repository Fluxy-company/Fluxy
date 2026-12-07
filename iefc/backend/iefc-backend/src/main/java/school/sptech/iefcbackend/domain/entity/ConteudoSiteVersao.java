package school.sptech.iefcbackend.domain.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "tb_conteudo_site_versao")
public class ConteudoSiteVersao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conteudo_site_versao_id")
    private Long id;

    @Column(nullable = false, length = 100)
    private String chave;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String valor;

    @Column(nullable = false)
    private LocalDateTime publicadoEm;

    @Column(length = 255)
    private String publicadoPor;

    public ConteudoSiteVersao() {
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

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public LocalDateTime getPublicadoEm() {
        return publicadoEm;
    }

    public void setPublicadoEm(LocalDateTime publicadoEm) {
        this.publicadoEm = publicadoEm;
    }

    public String getPublicadoPor() {
        return publicadoPor;
    }

    public void setPublicadoPor(String publicadoPor) {
        this.publicadoPor = publicadoPor;
    }
}

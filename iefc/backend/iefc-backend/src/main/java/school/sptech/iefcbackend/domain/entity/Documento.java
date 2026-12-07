package school.sptech.iefcbackend.domain.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "tb_documentos")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "documento_id")
    private Long id;

    @Column(nullable = false, length = 255)
    private String nomeOriginal;

    @Column(length = 255)
    private String titulo;

    @Column(nullable = false, unique = true, length = 255)
    private String chaveS3;

    @Column(nullable = false, length = 120)
    private String contentType;

    @Column(nullable = false)
    private Long tamanho;

    @Column(nullable = false, length = 255)
    private String enviadoPor;

    @Column(nullable = false)
    private LocalDateTime dataEnvio;

    public Documento() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeOriginal() {
        return nomeOriginal;
    }

    public void setNomeOriginal(String nomeOriginal) {
        this.nomeOriginal = nomeOriginal;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getChaveS3() {
        return chaveS3;
    }

    public void setChaveS3(String chaveS3) {
        this.chaveS3 = chaveS3;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getTamanho() {
        return tamanho;
    }

    public void setTamanho(Long tamanho) {
        this.tamanho = tamanho;
    }

    public String getEnviadoPor() {
        return enviadoPor;
    }

    public void setEnviadoPor(String enviadoPor) {
        this.enviadoPor = enviadoPor;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(LocalDateTime dataEnvio) {
        this.dataEnvio = dataEnvio;
    }
}


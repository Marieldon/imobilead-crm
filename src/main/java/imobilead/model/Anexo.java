package imobilead.model;

import java.time.LocalDateTime;

public class Anexo {
    private int id;
    private String nomeOriginal;
    private String caminhoArquivo;
    private String tipo;
    private long tamanhoBytes;
    private LocalDateTime dataEnvio;
    private Integer idCliente;
    private Integer idOportunidade;

    public Anexo() {
    }

    public Anexo(int id, String nomeOriginal, String caminhoArquivo, String tipo,
                 long tamanhoBytes, LocalDateTime dataEnvio, Integer idCliente, Integer idOportunidade) {
        this.id = id;
        this.nomeOriginal = nomeOriginal;
        this.caminhoArquivo = caminhoArquivo;
        this.tipo = tipo;
        this.tamanhoBytes = tamanhoBytes;
        this.dataEnvio = dataEnvio;
        this.idCliente = idCliente;
        this.idOportunidade = idOportunidade;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeOriginal() {
        return nomeOriginal;
    }

    public void setNomeOriginal(String nomeOriginal) {
        this.nomeOriginal = nomeOriginal;
    }

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public long getTamanhoBytes() {
        return tamanhoBytes;
    }

    public void setTamanhoBytes(long tamanhoBytes) {
        this.tamanhoBytes = tamanhoBytes;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(LocalDateTime dataEnvio) {
        this.dataEnvio = dataEnvio;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public Integer getIdOportunidade() {
        return idOportunidade;
    }

    public void setIdOportunidade(Integer idOportunidade) {
        this.idOportunidade = idOportunidade;
    }
}
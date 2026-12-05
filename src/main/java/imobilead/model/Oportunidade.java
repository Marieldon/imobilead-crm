package imobilead.model;

import imobilead.exception.RegraNegocioException;

import java.time.LocalDate;

public class Oportunidade {
    private int id;
    private Cliente cliente;
    private Imovel imovelDeInteresse;
    private StatusFunil status;
    private double valorProposta;
    private LocalDate dataPrevista;
    private String justificativaPerda;

    public Oportunidade(Cliente cliente, Imovel imovelDeInteresse, double valorProposta, LocalDate dataPrevista) {
        this.cliente = cliente;
        this.imovelDeInteresse = imovelDeInteresse;
        this.valorProposta = valorProposta;
        this.dataPrevista = dataPrevista;
        this.status = StatusFunil.NOVO_LEAD;
    }

    // usado pelo DAO para reconstruir uma oportunidade salva
    public Oportunidade(int id, Cliente cliente, Imovel imovelDeInteresse, StatusFunil status,
                        double valorProposta, LocalDate dataPrevista, String justificativaPerda) {
        this.id = id;
        this.cliente = cliente;
        this.imovelDeInteresse = imovelDeInteresse;
        this.status = status;
        this.valorProposta = valorProposta;
        this.dataPrevista = dataPrevista;
        this.justificativaPerda = justificativaPerda;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Imovel getImovelDeInteresse() {
        return imovelDeInteresse;
    }

    public StatusFunil getStatus() {
        return status;
    }

    public double getValorProposta() {
        return valorProposta;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public String getJustificativaPerda() {
        return justificativaPerda;
    }

    public void setValorProposta(double valorProposta) {
        this.valorProposta = valorProposta;
    }

    public void setDataPrevista(LocalDate dataPrevista) {
        this.dataPrevista = dataPrevista;
    }

    public void avancarFunil() throws RegraNegocioException {
        if (status == StatusFunil.FECHADO_GANHO || status == StatusFunil.PERDIDO) {
            throw new RegraNegocioException("Oportunidade encerrada não pode avançar.");
        }

        StatusFunil[] etapas = StatusFunil.values();
        int proximoIndice = status.ordinal() + 1;

        if (proximoIndice >= etapas.length || etapas[proximoIndice] == StatusFunil.PERDIDO) {
            throw new RegraNegocioException("Não há próxima etapa automática a partir de " + status + ".");
        }

        this.status = etapas[proximoIndice];
    }

    public void marcarComoPerdido(String motivo) throws RegraNegocioException {
        if (status == StatusFunil.FECHADO_GANHO || status == StatusFunil.PERDIDO) {
            throw new RegraNegocioException("Oportunidade já encerrada.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new RegraNegocioException("É obrigatório justificar a perda.");
        }

        this.status = StatusFunil.PERDIDO;
        this.justificativaPerda = motivo.trim();
    }

    @Override
    public String toString() {
        return "Oportunidade #" + id + " | Cliente: " + cliente.getNome()
                + " | Imovel: " + imovelDeInteresse.getMorada()
                + " | Status: " + status
                + " | Valor proposto: " + valorProposta;
    }
}
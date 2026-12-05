package imobilead.model;

public class Imovel {
    private int id;
    private String morada;
    private String tipo;
    private double valor;

    public Imovel(String morada, String tipo, double valor) {
        this.morada = morada;
        this.tipo = tipo;
        this.valor = valor;
    }

    public Imovel(int id, String morada, String tipo, double valor) {
        this.id = id;
        this.morada = morada;
        this.tipo = tipo;
        this.valor = valor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMorada() {
        return morada;
    }

    public void setMorada(String morada) {
        this.morada = morada;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Imovel #" + id + " | Morada: " + morada + " | Tipo: " + tipo + " | Valor: " + valor;
    }
}
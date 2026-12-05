package imobilead.model;

public class Cliente {
    private int id;
    private Usuario corretorResponsavel;
    private String nome;
    private double orcamentoMaximo;
    private String classificacao;
    private String telefone;
    private String email;
    private String caminhoFoto;

    public Cliente(Usuario corretorResponsavel, String nome, double orcamentoMaximo,
                   String classificacao, String telefone, String email, String caminhoFoto) {
        this.corretorResponsavel = corretorResponsavel;
        this.nome = nome;
        this.orcamentoMaximo = orcamentoMaximo;
        this.classificacao = classificacao;
        this.telefone = telefone;
        this.email = email;
        this.caminhoFoto = caminhoFoto;
    }

    public Cliente(int id, Usuario corretorResponsavel, String nome, double orcamentoMaximo,
                   String classificacao, String telefone, String email, String caminhoFoto) {
        this(corretorResponsavel, nome, orcamentoMaximo, classificacao, telefone, email, caminhoFoto);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Usuario getCorretorResponsavel() {
        return corretorResponsavel;
    }

    public void setCorretorResponsavel(Usuario corretorResponsavel) {
        this.corretorResponsavel = corretorResponsavel;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getOrcamentoMaximo() {
        return orcamentoMaximo;
    }

    public void setOrcamentoMaximo(double orcamentoMaximo) {
        this.orcamentoMaximo = orcamentoMaximo;
    }

    public String getClassificacao() {
        return classificacao;
    }

    public void setClassificacao(String classificacao) {
        this.classificacao = classificacao;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }

    @Override
    public String toString() {
        String nomeCorretor = (corretorResponsavel != null) ? corretorResponsavel.getNome() : "Sem corretor";
        return "Cliente #" + id + " | Nome: " + nome + " | Corretor: " + nomeCorretor
                + " | Classificacao: " + classificacao + " | Tel: " + telefone
                + " | Email: " + email + " | Orcamento Maximo: " + orcamentoMaximo
                + " | Foto: " + caminhoFoto;
    }
}
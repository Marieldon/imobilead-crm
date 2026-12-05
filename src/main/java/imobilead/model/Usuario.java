package imobilead.model;
public abstract class Usuario {
    private int id;
    private String nome;
    private String cpf;
    private String senhaHash;

    public Usuario(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Usuario(int id, String nome, String cpf, String senhaHash) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.senhaHash = senhaHash;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public abstract String getPerfil();

    public abstract void exibirPerfil();
}
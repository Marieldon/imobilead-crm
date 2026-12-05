package imobilead.model;
public class Administrador extends Usuario {
    private String departamento;

    public Administrador(int id, String nome, String departamento) {
        super(id, nome);
        this.departamento = departamento;
    }

    public Administrador(int id, String nome, String cpf, String senhaHash, String departamento) {
        super(id, nome, cpf, senhaHash);
        this.departamento = departamento;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public String getPerfil() {
        return "ADMIN";
    }

    @Override
    public void exibirPerfil() {
        System.out.println("Perfil: Administrador | Departamento: " + this.departamento);
    }
}
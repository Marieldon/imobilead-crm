package imobilead.model;
public class Corretor extends Usuario {
    private String licencaAMI;

    public Corretor(int id, String nome, String licencaAMI) {
        super(id, nome);
        this.licencaAMI = licencaAMI;
    }

    public Corretor(int id, String nome, String cpf, String senhaHash, String licencaAMI) {
        super(id, nome, cpf, senhaHash);
        this.licencaAMI = licencaAMI;
    }

    public String getLicencaAMI() {
        return licencaAMI;
    }

    public void setLicencaAMI(String licencaAMI) {
        this.licencaAMI = licencaAMI;
    }

    @Override
    public String getPerfil() {
        return "CORRETOR";
    }

    @Override
    public void exibirPerfil() {
        System.out.println("Perfil: Corretor | Licenca AMI: " + this.licencaAMI);
    }
}
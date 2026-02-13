package unoeste.fipp.dentistafx.db.entities;

public class Usuario extends Pessoa{
    private int nivel;
    private String senha;

    public Usuario(int id, String nome, int nivel, String senha) {
        super(id, nome);
        this.nivel = nivel;
        this.senha = senha;
    }

    public Usuario(String nome, int nivel, String senha) {
        super(nome);
        this.nivel = nivel;
        this.senha = senha;
    }

    public Usuario(String nome, String senha)
    {
        super(nome);
        this.senha = senha;
    }

    public Usuario() {
        super();
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}

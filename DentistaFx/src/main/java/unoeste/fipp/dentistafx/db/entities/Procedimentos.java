package unoeste.fipp.dentistafx.db.entities;

public class Procedimentos {
    int id;
    String desc;
    double tempo;
    double valor;

    public Procedimentos(int id, String desc, double tempo, double valor) {
        this.id = id;
        this.desc = desc;
        this.tempo = tempo;
        this.valor = valor;
    }

    public Procedimentos() {
        this(0, "", 0.0, 0);
    }

    public Procedimentos(String desc, double tempo, double valor) {
        this(0, desc, tempo, valor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public double getTempo() {
        return tempo;
    }

    public void setTempo(double tempo) {
        this.tempo = tempo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }
}

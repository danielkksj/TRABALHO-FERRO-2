package unoeste.fipp.dentistafx.db.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Agenda {
    private Pessoa dentista;
    private LocalDate data;
    private List<Horario> horarioList;

    public Agenda(Pessoa dentista, LocalDate data) {
        this.dentista = dentista;
        this.data = data;
        horarioList=new ArrayList<>();
        //criando os 10 horários de atendimento diário
        for(int i=0;i<10;i++){
            horarioList.add(new Horario());
        }
    }

    public boolean addHorario(Paciente paciente, int sequencia){
        return horarioList.set(sequencia,new Horario(sequencia,paciente))!=null;
    }
    public Horario getHorario(int sequencia){
        return horarioList.get(sequencia-1); //assumindo que o primeiro horário é o horario 1
    }

    public Pessoa getDentista() {
        return dentista;
    }

    public void setDentista(Pessoa dentista) {
        this.dentista = dentista;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public List<Horario> getHorarioList() {
        return horarioList;
    }

    public void setHorarioList(java.util.List<Horario> horarioList) {
        this.horarioList = horarioList;
    }

}

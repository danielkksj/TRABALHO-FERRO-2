package unoeste.fipp.dentistafx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import unoeste.fipp.dentistafx.db.dals.AgendaDal;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoViewController {

    @FXML private ComboBox<Dentista> cbDentista;
    @FXML private DatePicker dpDiaConsulta;
    @FXML private TableView<Horario> tableView;
    @FXML private TableColumn<Horario, String> colHora;
    @FXML private TableColumn<Horario, String> colPaciente;

    private final AgendaDal agendaDal = new AgendaDal();
    private Agenda agendaAtual;

    @FXML
    public void initialize() {
        PessoaDal pessoaDal = new PessoaDal();

// Busca todos os dentistas
        List<Pessoa> pessoas = pessoaDal.get("", new Dentista("", 0, "", ""));
        List<Dentista> dentistas = new ArrayList<>();
        for (Pessoa p : pessoas) if (p instanceof Dentista) dentistas.add((Dentista) p);
        System.out.println("Dentistas: " + dentistas);
        cbDentista.setItems(FXCollections.observableArrayList(dentistas));
        cbDentista.setConverter(new StringConverter<>() {
            @Override public String toString(Dentista d) { return d == null ? "" : d.getNome() + " (CRO " + d.getCro() + ")"; }
            @Override public Dentista fromString(String s) { return null; }
        });


        // Data padrão = hoje; agenda inicia vazia até selecionar dentista
        dpDiaConsulta.setValue(LocalDate.now());

        // Colunas: hora formatada e nome do paciente
        colHora.setCellValueFactory(data -> {
            int seq = data.getValue().getSequencia();
            int hora = 8 + seq;
            String h = (hora < 10 ? "0" : "") + hora + ":00";
            return javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> h));
        });

        colPaciente.setCellValueFactory(data -> {
            Paciente p = data.getValue().getPaciente();
            String nome = (p == null) ? "— livre —" : p.getNome();
            return javafx.beans.property.SimpleStringProperty.stringExpression(javafx.beans.binding.Bindings.createStringBinding(() -> nome));
        });

        tableView.setItems(FXCollections.observableArrayList());
        tableView.setRowFactory(tv -> {
            TableRow<Horario> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    editarSlot(row.getItem());
                }
            });
            return row;
        });
    }

    private void carregarAgenda() {
        Dentista d = cbDentista.getValue();
        LocalDate data = dpDiaConsulta.getValue();
        if (d == null || data == null) {
            tableView.setItems(FXCollections.observableArrayList());
            return;
        }
        agendaAtual = agendaDal.get(d, data);
        ObservableList<Horario> obs = FXCollections.observableArrayList(agendaAtual.getHorarioList());
        tableView.setItems(obs);
    }

    /** Janela simples para escolher/limpar paciente e editar relato (mínimo viável) */
    private void editarSlot(Horario slot) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Editar Slot das " + (8 + slot.getSequencia()) + ":00");

        // Campos
        TextField tfPacienteId = new TextField(slot.getPaciente() == null ? "" : String.valueOf(slot.getPaciente().getId()));
        tfPacienteId.setPromptText("ID do paciente (deixe vazio para liberar)");

        TextArea taRelato = new TextArea(slot.getAtendimento() == null ? "" : slot.getAtendimento().getRelato());
        taRelato.setPromptText("Relato do atendimento (opcional)");

        VBox v = new VBox(8, new Label("Paciente (ID):"), tfPacienteId, new Label("Relato:"), taRelato);
        v.setPrefWidth(420);
        dlg.getDialogPane().setContent(v);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                String idTxt = tfPacienteId.getText().trim();
                if (idTxt.isEmpty()) {
                    // libera slot
                    slot.setPaciente(null);
                    slot.setAtendimento(new Atendimento(""));
                } else {
                    try {
                        int id = Integer.parseInt(idTxt);
                        System.out.println(id);
                        PessoaDal dal = new PessoaDal();
                        Pessoa p = dal.get(id);
                        System.out.println(p);
                        if (p instanceof Paciente) {
                            slot.setPaciente((Paciente) p);
                            Atendimento at = slot.getAtendimento();
                            if (at == null) at = new Atendimento("");
                            at.setRelato(taRelato.getText());
                            slot.setAtendimento(at);
                        } else {
                            new Alert(Alert.AlertType.WARNING, "ID não é de um paciente.").showAndWait();
                        }
                    } catch (NumberFormatException ex) {
                        new Alert(Alert.AlertType.ERROR, "ID inválido.").showAndWait();
                    }
                }
                tableView.refresh();
            }
            return null;
        });

        dlg.showAndWait();
    }

    @FXML
    void onAgendar(ActionEvent event) {
        if (agendaAtual == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione um dentista e uma data.").showAndWait();
            return;
        }
        if (agendaDal.gravar(agendaAtual)) {
            new Alert(Alert.AlertType.INFORMATION, "Agenda salva!").showAndWait();
            carregarAgenda();
        } else {
            new Alert(Alert.AlertType.ERROR, "Falha ao salvar agenda.").showAndWait();
        }
    }

    @FXML
    void onCancelarAgendamento(ActionEvent event) {
        Horario sel = tableView.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecione um horário na tabela.").showAndWait();
            return;
        }
        sel.setPaciente(null);
        sel.setAtendimento(new Atendimento(""));
        tableView.refresh();
    }

    @FXML
    void onMaterial(ActionEvent event) {
        new Alert(Alert.AlertType.INFORMATION, "Abrir tela de Materiais (já existente).").showAndWait();
    }

    @FXML
    void onMedico(ActionEvent event) {
        new Alert(Alert.AlertType.INFORMATION, "Abrir tela de Dentistas (já existente).").showAndWait();
    }

    @FXML
    void onPaciente(ActionEvent event) {
        new Alert(Alert.AlertType.INFORMATION, "Abrir tela de Pacientes (já existente).").showAndWait();
    }

    @FXML
    void onProcedimento(ActionEvent event) {
        new Alert(Alert.AlertType.INFORMATION, "Abrir tela de Procedimentos (já existente).").showAndWait();
    }

    @FXML
    void onTrocouData(ActionEvent event) {
        carregarAgenda();
    }

    @FXML
    void onTrocouDentista(ActionEvent event) {
        carregarAgenda();
    }
}

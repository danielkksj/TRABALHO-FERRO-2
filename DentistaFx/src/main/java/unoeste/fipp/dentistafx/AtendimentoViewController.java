package unoeste.fipp.dentistafx;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import unoeste.fipp.dentistafx.db.dals.AgendaDal;
import unoeste.fipp.dentistafx.db.dals.MaterialDal;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.dals.ProcedimentosDal;
import unoeste.fipp.dentistafx.db.entities.*;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AtendimentoViewController {

    // Filtros
    @FXML private DatePicker dpDia;
    @FXML private ComboBox<Dentista> cbDentista;
    @FXML private ComboBox<String> cbHora;

    // Dados do atendimento
    @FXML private TextArea taRelato;

    // Materiais
    @FXML private TableView<ItemMatRow> tblMateriais;
    @FXML private TableColumn<ItemMatRow, String> colMat;
    @FXML private TableColumn<ItemMatRow, Integer> colQtMat;

    // Procedimentos
    @FXML private TableView<ItemProcRow> tblProced;
    @FXML private TableColumn<ItemProcRow, String> colProc;
    @FXML private TableColumn<ItemProcRow, Integer> colQtProc;

    // Estado corrente
    private final AgendaDal agendaDal = new AgendaDal();
    private final MaterialDal materialDal = new MaterialDal();
    private final ProcedimentosDal procedimentosDal = new ProcedimentosDal();

    private Agenda agendaAtual;             // agenda do dia/dentista
    private Horario slotAtual;              // slot correspondente ao horário escolhido (0..10)

    private final ObservableList<ItemMatRow> obsMateriais = FXCollections.observableArrayList();
    private final ObservableList<ItemProcRow> obsProced = FXCollections.observableArrayList();


    // linhas das tabelas
    public static class ItemMatRow {
        private final Material material;
        private final IntegerProperty quant = new SimpleIntegerProperty(0);
        public ItemMatRow(Material material, int q) { this.material = material; this.quant.set(q); }
        public String getDescricao() { return material.getDescricao(); }
        public int getQuant() { return quant.get(); }
        public void setQuant(int q) { quant.set(q); }
        public IntegerProperty quantProperty() { return quant; }
        public Material getMaterial() { return material; }
    }
    public static class ItemProcRow {
        private final Procedimentos proc;
        private final IntegerProperty quant = new SimpleIntegerProperty(0);
        public ItemProcRow(Procedimentos p, int q) { this.proc = p; this.quant.set(q); }
        public String getDescricao() { return proc.getDesc(); }
        public int getQuant() { return quant.get(); }
        public void setQuant(int q) { quant.set(q); }
        public IntegerProperty quantProperty() { return quant; }
        public Procedimentos getProced() { return proc; }
    }

    @FXML
    public void initialize() {
        // Data padrão
        dpDia.setValue(LocalDate.now());

        // Horários 8..18 (label) mapeando para sequência 0..10
        ObservableList<String> horas = FXCollections.observableArrayList();
        for (int seq = 0; seq <= 10; seq++) {
            int h = 8 + seq;
            horas.add(String.format("%02d:00", h));
        }
        cbHora.setItems(horas);
        cbHora.getSelectionModel().select(0);

        // Dentistas
        carregarDentistas();

        // Tabelas
        colMat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescricao()));
        colQtMat.setCellValueFactory(data -> data.getValue().quantProperty().asObject());

        colProc.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescricao()));
        colQtProc.setCellValueFactory(data -> data.getValue().quantProperty().asObject());

        tblMateriais.setItems(obsMateriais);
        tblProced.setItems(obsProced);
    }

    private void carregarDentistas() {
        PessoaDal pessoaDal = new PessoaDal();
        List<Pessoa> pessoas = pessoaDal.get("", new Dentista("", 0, "", ""));
        List<Dentista> dentistas = new ArrayList<>();
        for (Pessoa p : pessoas) if (p instanceof Dentista) dentistas.add((Dentista) p);

        cbDentista.setItems(FXCollections.observableArrayList(dentistas));
        cbDentista.setConverter(new StringConverter<>() {
            @Override public String toString(Dentista d) { return d == null ? "" : d.getNome() + " (CRO " + d.getCro() + ")"; }
            @Override public Dentista fromString(String s) { return null; }
        });
        if (!dentistas.isEmpty()) cbDentista.getSelectionModel().select(0);
    }

    // Botão "Carregar"
    @FXML
    public void onCarregar() {
        Dentista den = cbDentista.getValue();
        LocalDate data = dpDia.getValue();
        int seq = cbHora.getSelectionModel().getSelectedIndex(); // 0..10

        if (den == null || data == null || seq < 0) {
            alerta(Alert.AlertType.INFORMATION, "Selecione data, dentista e horário.");
            return;
        }

        agendaAtual = agendaDal.get(den, data);
        if (agendaAtual == null || agendaAtual.getHorarioList() == null) {
            alerta(Alert.AlertType.ERROR, "Falha ao carregar agenda.");
            return;
        }

        slotAtual = agendaAtual.getHorarioList().get(seq);
        if (slotAtual.getAtendimento() == null) slotAtual.setAtendimento(new Atendimento(""));
        // relato
        taRelato.setText(slotAtual.getAtendimento().getRelato() == null ? "" : slotAtual.getAtendimento().getRelato());

        // materiais
        obsMateriais.clear();
        for (Atendimento.MatItem m : slotAtual.getAtendimento().getMaterialList()) {
            obsMateriais.add(new ItemMatRow(m.material(), m.quant()));
        }

        // procedimentos
        obsProced.clear();
        for (Atendimento.ProcItem p : slotAtual.getAtendimento().getProcedimentoList()) {
            obsProced.add(new ItemProcRow(p.procedimento(), p.quant()));
        }
    }

    // Materiais
    @FXML
    public void onAddMaterial() {
        Optional<Integer> idOpt = solicitarInteiro("Adicionar Material", "Informe o ID do Material:");
        if (idOpt.isEmpty()) return;
        Material m = materialDal.get(idOpt.get());
        if (m == null) { alerta(Alert.AlertType.WARNING, "Material não encontrado."); return; }

        Optional<Integer> qOpt = solicitarInteiro("Quantidade", "Informe a quantidade:");
        if (qOpt.isEmpty() || qOpt.get() <= 0) return;

        // Se já existe, soma
        for (ItemMatRow row : obsMateriais) {
            if (row.getMaterial().getId() == m.getId()) {
                row.setQuant(row.getQuant() + qOpt.get());
                tblMateriais.refresh();
                return;
            }
        }
        obsMateriais.add(new ItemMatRow(m, qOpt.get()));
    }

    @FXML
    public void onRemMaterial() {
        ItemMatRow sel = tblMateriais.getSelectionModel().getSelectedItem();
        if (sel != null) obsMateriais.remove(sel);
    }

    // Procedimentos
    @FXML
    public void onAddProced() {
        Optional<Integer> idOpt = solicitarInteiro("Adicionar Procedimento", "Informe o ID do Procedimento:");
        if (idOpt.isEmpty()) return;
        Procedimentos p = procedimentosDal.get(idOpt.get());
        if (p == null) { alerta(Alert.AlertType.WARNING, "Procedimento não encontrado."); return; }

        Optional<Integer> qOpt = solicitarInteiro("Quantidade", "Informe a quantidade:");
        if (qOpt.isEmpty() || qOpt.get() <= 0) return;

        for (ItemProcRow row : obsProced) {
            if (row.getProced().getId() == p.getId()) {
                row.setQuant(row.getQuant() + qOpt.get());
                tblProced.refresh();
                return;
            }
        }
        obsProced.add(new ItemProcRow(p, qOpt.get()));
    }

    @FXML
    public void onRemProced() {
        ItemProcRow sel = tblProced.getSelectionModel().getSelectedItem();
        if (sel != null) obsProced.remove(sel);
    }

    // Botão "Salvar"
    @FXML
    public void onSalvar() {
        if (agendaAtual == null || slotAtual == null) {
            alerta(Alert.AlertType.INFORMATION, "Carregue primeiro a consulta (data/dentista/horário).");
            return;
        }
        if (slotAtual.getPaciente() == null) {
            alerta(Alert.AlertType.WARNING, "Não há paciente agendado neste horário.");
            return;
        }

        // Atualiza relato
        Atendimento at = slotAtual.getAtendimento();
        if (at == null) at = new Atendimento("");
        at.setRelato(taRelato.getText() == null ? "" : taRelato.getText());

        // Recria listas a partir das tabelas
        // (limpamos e adicionamos novamente)
        // Materiais
        List<Atendimento.MatItem> mats = new ArrayList<>();
        for (ItemMatRow row : obsMateriais) {
            mats.add(new Atendimento.MatItem(row.getMaterial(), row.getQuant()));
        }
        // Procedimentos
        List<Atendimento.ProcItem> procs = new ArrayList<>();
        for (ItemProcRow row : obsProced) {
            procs.add(new Atendimento.ProcItem(row.getProced(), row.getQuant()));
        }

        // Como Atendimento guarda internamente as listas, usamos add... após “reset” simples:
        // (cria novo objeto e repopula)
        Atendimento novo = new Atendimento(at.getRelato());
        for (Atendimento.MatItem m : mats) novo.addMaterial(m.quant(), m.material());
        for (Atendimento.ProcItem p : procs) novo.addProcedimento(p.quant(), p.procedimento());
        slotAtual.setAtendimento(novo);

        // Persiste a agenda do dia (o método gravar já cuida de regravar apenas os slots usados)
        boolean ok = agendaDal.gravar(agendaAtual);
        if (ok) {
            alerta(Alert.AlertType.INFORMATION, "Atendimento salvo!");
        } else {
            alerta(Alert.AlertType.ERROR, "Falha ao salvar atendimento.");
        }
    }

    // Utilidades de diálogo
    private Optional<Integer> solicitarInteiro(String titulo, String msg) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle(titulo);
        dlg.setHeaderText(null);
        dlg.setContentText(msg);
        Optional<String> ans = dlg.showAndWait();
        try {
            if (ans.isPresent()) return Optional.of(Integer.parseInt(ans.get().trim()));
        } catch (NumberFormatException ignored) {}
        return Optional.empty();
    }

    private void alerta(Alert.AlertType type, String msg) {
        new Alert(type, msg).showAndWait();
    }

    // helper genérico para abrir telas
    private void openScene(String fxml, String title) {
        try {
            Stage stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource(fxml));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR,
                    "Falha ao abrir \"" + title + "\":\n" + ex.getMessage()).showAndWait();
        }
    }

    // === Handlers chamados no MenuBar do FXML ===
    @FXML
    void onPaciente(ActionEvent e) { openScene("paciente-table-view.fxml", "Paciente"); }

    @FXML
    void onMedico(ActionEvent e)   { openScene("dentista-table-view.fxml", "Dentista"); }

    @FXML
    void onMaterial(ActionEvent e) { openScene("material-table-view.fxml", "Material"); }

    @FXML
    void onProcedimento(ActionEvent e) { openScene("procedimentos-table-view.fxml", "Procedimentos"); }

}

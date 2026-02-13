package unoeste.fipp.dentistafx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuBar;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.view.JasperViewer;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.utils.Seguranca;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperPrint;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.sql.ResultSet;
import javafx.scene.control.TextInputDialog;
import java.util.Optional;

public class MenuController {

    public MenuBar lblMenu;

    private Integer promptInt(String titulo, String msg) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle(titulo);
        dlg.setHeaderText(null);
        dlg.setContentText(msg);
        Optional<String> ans = dlg.showAndWait();
        if (ans.isEmpty()) return null;
        try { return Integer.parseInt(ans.get().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private String promptString(String title, String message) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(message);
        dialog.setContentText("Digite o valor:");

        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }


    // ========= util =========
    private void openScene(String fxml, String title) throws IOException {
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    private String generateSQL(String dataInicio, String dataFim, String dentistaNome) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
                .append("    c.con_id, ")
                .append("    c.con_data, ")
                .append("    c.con_horario, ")
                .append("    c.con_relato, ")
                .append("    c.con_efetivado, ")
                .append("    d.den_nome AS dentista_nome, ")
                .append("    p.pac_nome AS paciente_nome, ")
                .append("    cm.mat_id, ")
                .append("    cm.cm_quant AS qtd_mat, ")
                .append("    cp.pro_id, ")
                .append("    cp.cp_quant AS qtd_proc ")
                .append("FROM ")
                .append("    public.consulta c ")
                .append("JOIN ")
                .append("    public.dentista d ON c.den_id = d.den_id ")
                .append("JOIN ")
                .append("    public.paciente p ON c.pac_id = p.pac_id ")
                .append("LEFT JOIN ")
                .append("    public.cons_mat cm ON c.con_id = cm.con_id ")
                .append("LEFT JOIN ")
                .append("    public.cons_proc cp ON c.con_id = cp.con_id ")
                .append("WHERE ")
                .append("    c.con_data BETWEEN '").append(dataInicio).append("' AND '").append(dataFim).append("' ");

        // Adiciona o filtro de dentista se informado
        if (dentistaNome != null && !dentistaNome.isEmpty()) {
            sql.append("AND d.den_nome LIKE '%").append(dentistaNome).append("%' ");
        }

        sql.append("ORDER BY c.con_data, c.con_horario");

        return sql.toString();
    }


    private void gerarRelatorio(String sql, String jrxmlClasspath, String titulo) {
        try {
            ResultSet rs = SingletonDB.getConexao().consultar(sql);
            JRResultSetDataSource jrRS = new JRResultSetDataSource(rs);

            try (java.io.InputStream in = DentalFXApplication.class.getResourceAsStream(jrxmlClasspath)) {
                if (in == null) {
                    throw new IllegalStateException("JRXML não encontrado no classpath: " + jrxmlClasspath);
                }

                JasperReport report = JasperCompileManager.compileReport(in);

                JasperPrint print = JasperFillManager.fillReport(report, null, jrRS);
                JasperViewer viewer = new JasperViewer(print, false);
                viewer.setExtendedState(JasperViewer.MAXIMIZED_BOTH);
                viewer.setTitle(titulo);
                viewer.setVisible(true);
            }
        } catch (JRException e) {
            e.printStackTrace();
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR,
                    "Erro Jasper: " + e.getMessage()).showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR,
                    "Erro: " + e.getMessage()).showAndWait();
        }
    }

    // ========= sessao =========
    @FXML
    void onFechar(ActionEvent event) throws IOException {
        lblMenu.getScene().getWindow().hide();
        Stage stage = new Stage();
        String fxml = "login-view.fxml";
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Login: ");
        stage.setScene(scene);
        stage.show();
    }

    // ========= cadastros =========
    @FXML
    void onMaterial(ActionEvent event) throws IOException {
        openScene("material-table-view.fxml", "Material");
    }

    @FXML
    void onProcedimento(ActionEvent event) throws IOException {
        openScene("procedimentos-table-view.fxml", "Procedimentos");
    }

    @FXML
    public void onPaciente(ActionEvent actionEvent) throws IOException {
        openScene("paciente-table-view.fxml", "Paciente");
    }

    @FXML
    public void onDentista(ActionEvent actionEvent) throws IOException {
        openScene("dentista-table-view.fxml", "Dentista");
    }

    @FXML
    public void onUsuario(ActionEvent actionEvent) throws IOException {
        openScene("usuario-table-view.fxml", "Usuário");
    }

    // ========= operações (agenda / acompanhamento) =========
    @FXML
    public void onAgendamento(ActionEvent event) throws IOException {
        // FXML existente no projeto
        openScene("agendamento-view.fxml", "Agendamento");
    }

    @FXML
    public void onAcompanhar(ActionEvent event) throws IOException {
        openScene("atendimento-view.fxml", "Acompanhar Consulta");
    }

    // ========= relatórios =========
    @FXML
    void onRelMaterial(ActionEvent event) {
        gerarRelatorio(
                "SELECT * FROM material ORDER BY mat_desc",
                "/unoeste/fipp/dentistafx/reports/rel_materiais.jrxml",
                "Relatório de Materiais"
        );
    }

    @FXML
    void onRelPaciente(ActionEvent event) {
        gerarRelatorio(
                "SELECT * FROM paciente ORDER BY pac_cidade, pac_nome ASC",
                "/unoeste/fipp/dentistafx/reports/rel_pacientes.jrxml",
                "Relatório de Pacientes"
        );
    }

    @FXML
    void onRelProcedimento(ActionEvent event) {
        gerarRelatorio(
                "SELECT pro_id, pro_desc, pro_tempo, pro_valor FROM procedimento ORDER BY pro_desc",
                "/unoeste/fipp/dentistafx/reports/rel_procedimentos.jrxml",
                "Relatório de Procedimentos"
        );
    }

    @FXML
    void onRelAgendaDia(ActionEvent event) {
        String data = java.time.LocalDate.now().toString(); // "YYYY-MM-DD"

        String sql = ""
                + "SELECT c.con_data, c.con_horario, d.den_nome, p.pac_nome, p.pac_cpf "
                + "  FROM consulta c "
                + "  JOIN dentista d ON d.den_id = c.den_id "
                + "  JOIN paciente p ON p.pac_id = c.pac_id "
                + " WHERE c.con_data = '" + data + "' "
                + " ORDER BY d.den_nome, c.con_horario";

        gerarRelatorio(sql,
                "/unoeste/fipp/dentistafx/reports/rel_agenda_dia.jrxml",
                "Agenda do Dia");
    }

    @FXML
    void onRelFichaPaciente(ActionEvent event) {
        Integer pacId = promptInt("Ficha do Paciente", "Informe o ID do paciente:");
        if (pacId == null) return;

        String sql = """
        (SELECT
            p.pac_id, p.pac_nome, p.pac_cpf, p.pac_email, p.pac_fone,
            p.pac_cep, p.pac_rua, p.pac_numero, p.pac_bairro, p.pac_cidade, p.pac_uf, p.pac_histo,
            c.con_id, c.con_data, c.con_horario, c.con_relato, d.den_nome,
            'MAT' AS tipo, m.mat_desc AS item_desc, cm.cm_quant AS quant
         FROM paciente p
         LEFT JOIN consulta c   ON c.pac_id = p.pac_id
         LEFT JOIN dentista d   ON d.den_id = c.den_id
         LEFT JOIN cons_mat cm  ON cm.con_id = c.con_id
         LEFT JOIN material m   ON m.mat_id = cm.mat_id
         WHERE p.pac_id = #PAC)
        UNION ALL
        (SELECT
            p.pac_id, p.pac_nome, p.pac_cpf, p.pac_email, p.pac_fone,
            p.pac_cep, p.pac_rua, p.pac_numero, p.pac_bairro, p.pac_cidade, p.pac_uf, p.pac_histo,
            c.con_id, c.con_data, c.con_horario, c.con_relato, d.den_nome,
            'PROC' AS tipo, pr.pro_desc AS item_desc, cp.cp_quant AS quant
         FROM paciente p
         LEFT JOIN consulta c     ON c.pac_id = p.pac_id
         LEFT JOIN dentista d     ON d.den_id = c.den_id
         LEFT JOIN cons_proc cp   ON cp.con_id = c.con_id
         LEFT JOIN procedimento pr ON pr.pro_id = cp.pro_id
         WHERE p.pac_id = #PAC)
        ORDER BY con_data, con_horario, tipo, item_desc
    """.replace("#PAC", String.valueOf(pacId));

        String jrxml = "/unoeste/fipp/dentistafx/reports/rel_ficha_paciente_legacy.jrxml";
        gerarRelatorio(sql, jrxml, "Ficha do Paciente");

    }

    @FXML
    void onRelAtendimento(ActionEvent event) {
        String dataInicio = promptString("Filtro de Atendimentos", "Informe a data inicial (yyyy-MM-dd):");
        if (dataInicio == null) return;

        String dataFim = promptString("Filtro de Atendimentos", "Informe a data final (yyyy-MM-dd):");
        if (dataFim == null) return;

        String dentistaNome = promptString("Filtro de Atendimentos", "Informe o nome do dentista (opcional):");

        String sql = generateSQL(dataInicio, dataFim, dentistaNome);

        gerarRelatorio(sql, "/unoeste/fipp/dentistafx/reports/rel_atendimentos.jrxml", "Relatório de Atendimentos");
    }

    // ========= backup/restore =========
    public void onBackup(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("sql file", "*.sql"));
        File bkp = fileChooser.showSaveDialog(null);
        if (bkp != null) {
            try {
                Seguranca.backup(bkp.getAbsolutePath(), "sisdentaldb");
                new Alert(Alert.AlertType.INFORMATION, "Backup concluído em:\n" + bkp.getAbsolutePath()).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Falha no backup:\n" + e.getMessage()).showAndWait();
            }
        }
    }

    public void onRestore(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("sql file", "*.sql"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            try {
                Seguranca.restore(file.getAbsolutePath(), "sisdentaldb");
                new Alert(Alert.AlertType.INFORMATION, "Restore concluído a partir de:\n" + file.getAbsolutePath()).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Falha no restore:\n" + e.getMessage()).showAndWait();
            }
        }
    }

    public void onSobre(ActionEvent actionEvent) throws IOException {
        openScene("sobre-view.fxml", "Sobre");
    }

    public void onTopicos(ActionEvent actionEvent) throws IOException {
        openScene("help-view.fxml", "Ajuda");
    }
}

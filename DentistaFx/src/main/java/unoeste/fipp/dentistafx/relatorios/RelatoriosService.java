package unoeste.fipp.dentistafx.relatorios;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.db.entities.*;

import java.sql.ResultSet;
import java.time.LocalDate;

public class RelatoriosService {

    public ObservableList<String> agendaDoDia(Dentista d, LocalDate data) {
        ObservableList<String> linhas = FXCollections.observableArrayList();
        String sql = """
            SELECT c.con_horario, p.pac_nome
              FROM consulta c
              JOIN paciente p ON p.pac_id = c.pac_id
             WHERE c.den_id = #DEN AND c.con_data = '#DATA'
             ORDER BY c.con_horario
        """.replace("#DEN", String.valueOf(d.getId()))
                .replace("#DATA", data.toString());

        try {
            ResultSet rs = SingletonDB.getConexao().consultar(sql);
            while (rs.next()) {
                int seq = rs.getInt("con_horario");
                int hora = 8 + seq;
                String nome = rs.getString("pac_nome");
                linhas.add(String.format("%02d:00  -  %s", hora, nome));
            }
        } catch (Exception e) {
            linhas.add("Erro: " + e.getMessage());
        }
        return linhas;
    }

    /** Atendimentos (faixa de datas e/ou dentista) */
    public ObservableList<String> atendimentos(LocalDate ini, LocalDate fim, Dentista d) {
        String filtroDen = d == null ? "" : " AND c.den_id = " + d.getId() + " ";
        String sql = """
            SELECT c.con_data, c.con_horario, den.den_nome, pac.pac_nome
              FROM consulta c
              JOIN dentista den ON den.den_id = c.den_id
              JOIN paciente pac ON pac.pac_id = c.pac_id
             WHERE c.con_data BETWEEN '#INI' AND '#FIM' #F
             ORDER BY c.con_data, c.con_horario
        """.replace("#INI", ini.toString())
                .replace("#FIM", fim.toString())
                .replace("#F", filtroDen);

        ObservableList<String> out = FXCollections.observableArrayList();
        try {
            ResultSet rs = SingletonDB.getConexao().consultar(sql);
            while (rs.next()) {
                int seq = rs.getInt("con_horario");
                int hora = 8 + seq;
                out.add(String.format("%s %02d:00  | %s  -> %s",
                        rs.getString("con_data"),
                        hora,
                        rs.getString("den_nome"),
                        rs.getString("pac_nome")));
            }
        } catch (Exception e) {
            out.add("Erro: " + e.getMessage());
        }
        return out;
    }

    /** Ficha do paciente: dados + histórico de atendimentos */
    public ObservableList<String> fichaPaciente(int pacId) {
        ObservableList<String> linhas = FXCollections.observableArrayList();
        try {
            ResultSet rs = SingletonDB.getConexao().consultar(
                    "SELECT pac_nome, pac_cpf, pac_email, pac_fone, pac_histo FROM paciente WHERE pac_id = " + pacId);
            if (rs.next()) {
                linhas.add("== DADOS DO PACIENTE ==");
                linhas.add("Nome: " + rs.getString("pac_nome"));
                linhas.add("CPF: " + rs.getString("pac_cpf"));
                linhas.add("E-mail: " + rs.getString("pac_email"));
                linhas.add("Fone: " + rs.getString("pac_fone"));
                linhas.add("Histórico clínico: " + rs.getString("pac_histo"));
            }
            linhas.add("");

            linhas.add("== ATENDIMENTOS ==");
            String sqlAt = "SELECT con_id, con_data, con_horario, con_relato FROM consulta WHERE pac_id = " + pacId + " ORDER BY con_data";
            ResultSet rsc = SingletonDB.getConexao().consultar(sqlAt);
            while (rsc.next()) {
                int conId = rsc.getInt("con_id");
                int hora = 8 + rsc.getInt("con_horario");
                linhas.add(String.format("%s %02d:00  -  Relato: %s",
                        rsc.getString("con_data"), hora, rsc.getString("con_relato")));

                // Materiais
                ResultSet rsm = SingletonDB.getConexao().consultar(
                        "SELECT m.mat_desc, cm.cm_quant FROM cons_mat cm JOIN material m ON m.mat_id=cm.mat_id WHERE cm.con_id=" + conId);
                while (rsm.next()) {
                    linhas.add("   MAT: " + rsm.getString("mat_desc") + " x" + rsm.getInt("cm_quant"));
                }
                // Procedimentos
                ResultSet rsp = SingletonDB.getConexao().consultar(
                        "SELECT p.pro_desc, cp.cp_quant FROM cons_proc cp JOIN procedimento p ON p.pro_id=cp.pro_id WHERE cp.con_id=" + conId);
                while (rsp.next()) {
                    linhas.add("   PROC: " + rsp.getString("pro_desc") + " x" + rsp.getInt("cp_quant"));
                }
            }
        } catch (Exception e) {
            linhas.add("Erro: " + e.getMessage());
        }
        return linhas;
    }
}

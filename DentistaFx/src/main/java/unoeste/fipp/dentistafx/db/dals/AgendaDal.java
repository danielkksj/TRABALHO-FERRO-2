package unoeste.fipp.dentistafx.db.dals;

import unoeste.fipp.dentistafx.db.entities.*;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AgendaDal {

    private static final boolean LOG_SQL = true;

    private void log(String tag, String msg) {
        if (LOG_SQL) System.out.println("[" + tag + "] " + msg);
    }

    /** Executa SQL DML que PODE afetar zero linhas (ex.: DELETE inicial). Ignora retorno. */
    private void execMayAffectZero(String sql) {
        if (LOG_SQL) System.out.println("[SQL/EXEC0] " + sql);
        SingletonDB.getConexao().manipular(sql);
    }

    /** Executa SQL DML e exige sucesso (retorno true do manipular). */
    private boolean execMustAffect(String sql) {
        if (LOG_SQL) System.out.println("[SQL/EXEC*] " + sql);
        return SingletonDB.getConexao().manipular(sql);
    }

    /** Executa SELECT com log. */
    private java.sql.ResultSet query(String sql) {
        if (LOG_SQL) System.out.println("[SQL/QUERY] " + sql);
        return SingletonDB.getConexao().consultar(sql);
    }

    /** Cria estrutura base (slots 8h..18h, passo 1h => sequencia 0..10) */
    private List<Horario> criaSlotsVazios() {
        List<Horario> lista = new ArrayList<>();
        for (int seq = 0; seq <= 10; seq++) {
            lista.add(new Horario(seq, null)); // paciente null => livre
        }
        return lista;
    }

    /** Carrega a agenda do dentista para a data (paciente e atendimento de cada slot) */
    public Agenda get(Dentista dentista, LocalDate data) {
        Agenda agenda = new Agenda(dentista, data);
        List<Horario> slots = criaSlotsVazios();

        String sql = """
            SELECT c.con_id, c.con_horario, c.pac_id, c.con_relato, c.con_efetivado
              FROM consulta c
             WHERE c.den_id = #DEN
               AND c.con_data = '#DATA'
             ORDER BY c.con_horario
        """;
        sql = sql.replace("#DEN", String.valueOf(dentista.getId()));
        sql = sql.replace("#DATA", data.toString());

        PessoaDal dalPessoa = new PessoaDal();
        MaterialDal dalMat = new MaterialDal();
        ProcedimentosDal dalProc = new ProcedimentosDal();

        ResultSet rs = SingletonDB.getConexao().consultar(sql);
        try {
            while (rs.next()) {
                int conId      = rs.getInt("con_id");
                int sequencia  = rs.getInt("con_horario"); // 0..10
                int pacId      = rs.getInt("pac_id");
                String relato  = rs.getString("con_relato");
                // boolean efetivado = rs.getBoolean("con_efetivado"); // se quiser exibir status

                // Paciente
                Paciente pac = null;
                if (pacId > 0) {
                    Pessoa p = dalPessoa.get(pacId);
                    if (p instanceof Paciente) pac = (Paciente) p;
                }

                // Atendimento (relato + materiais + procedimentos)
                Atendimento at = new Atendimento(relato == null ? "" : relato);

                // Materiais do atendimento
                String sqlMat = "SELECT cm.mat_id, cm.cm_quant FROM cons_mat cm WHERE cm.con_id = " + conId;
                ResultSet rsm = SingletonDB.getConexao().consultar(sqlMat);
                while (rsm.next()) {
                    int matId = rsm.getInt("mat_id");
                    int q     = rsm.getInt("cm_quant");
                    at.addMaterial(q, dalMat.get(matId));
                }

                // Procedimentos do atendimento
                String sqlProc = "SELECT cp.pro_id, cp.cp_quant FROM cons_proc cp WHERE cp.con_id = " + conId;
                ResultSet rsp = SingletonDB.getConexao().consultar(sqlProc);
                while (rsp.next()) {
                    int proId = rsp.getInt("pro_id");
                    int q     = rsp.getInt("cp_quant");
                    at.addProcedimento(q, dalProc.get(proId));
                }

                // Preenche no slot
                Horario slot = slots.get(sequencia);
                slot.setPaciente(pac);
                slot.setAtendimento(at);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar agenda: " + e.getMessage(), e);
        }

        agenda.setHorarioList(slots);
        return agenda;
    }

    /**
     * Salva a agenda inteira do dia/dentista.
     * Estratégia simples (coerente com seu enunciado):
     *  - Apaga cons_* e consulta do dia/dentista
     *  - Reinsere o que estiver preenchido nos slots
     */
    public boolean gravar(Agenda agenda) {
        int denId = agenda.getDentista().getId();
        String data = agenda.getData().toString();

        // 1) Limpeza do dia (pode afetar 0 linhas; não é erro)
        execMayAffectZero(
                "DELETE FROM cons_mat WHERE con_id IN (" +
                        "  SELECT con_id FROM consulta WHERE den_id=" + denId + " AND con_data='" + data + "'" +
                        ")"
        );
        execMayAffectZero(
                "DELETE FROM cons_proc WHERE con_id IN (" +
                        "  SELECT con_id FROM consulta WHERE den_id=" + denId + " AND con_data='" + data + "'" +
                        ")"
        );
        execMayAffectZero(
                "DELETE FROM consulta WHERE den_id=" + denId + " AND con_data='" + data + "'"
        );

        // 2) Regravação slot a slot
        for (Horario h : agenda.getHorarioList()) {
            if (h.getPaciente() == null) continue; // slot livre, não grava

            // Relato seguro (escapa aspas)
            String relato = "";
            if (h.getAtendimento() != null && h.getAtendimento().getRelato() != null) {
                relato = h.getAtendimento().getRelato().replace("'", "''");
            }

            log("SLOT", "INSERINDO den=" + denId + " data=" + data +
                    " seq=" + h.getSequencia() + " hora=" + (8 + h.getSequencia()) + ":00");

            // 2.1) Consulta
            String sqlIns =
                    "INSERT INTO consulta(con_data, con_horario, con_relato, pac_id, den_id, con_efetivado) " +
                            "VALUES ('" + data + "', " + h.getSequencia() + ", '" + relato + "', " +
                            h.getPaciente().getId() + ", " + denId + ", false)";
            if (!execMustAffect(sqlIns)) {
                log("ERRO", "Falha ao inserir consulta para seq=" + h.getSequencia());
                return false;
            }

            // 2.2) Recupera con_id da consulta recém inserida
            int conId = getConIdInserido(denId, data, h.getSequencia());
            if (conId <= 0) {
                log("ERRO", "Não foi possível recuperar con_id do slot seq=" + h.getSequencia());
                return false;
            }

            // 2.3) Itens do atendimento (se houver)
            if (h.getAtendimento() != null) {
                // Materiais
                java.util.List<Atendimento.MatItem> mats = h.getAtendimento().getMaterialList();
                if (mats != null) {
                    for (Atendimento.MatItem m : mats) {
                        String insMat = "INSERT INTO cons_mat(con_id, mat_id, cm_quant) VALUES (" +
                                conId + ", " + m.material().getId() + ", " + m.quant() + ")";
                        if (!execMustAffect(insMat)) {
                            log("ERRO", "Falha ao inserir cons_mat (con_id=" + conId + ")");
                            return false;
                        }
                    }
                }
                // Procedimentos
                java.util.List<Atendimento.ProcItem> procs = h.getAtendimento().getProcedimentoList();
                if (procs != null) {
                    for (Atendimento.ProcItem p : procs) {
                        String insProc = "INSERT INTO cons_proc(con_id, pro_id, cp_quant) VALUES (" +
                                conId + ", " + p.procedimento().getId() + ", " + p.quant() + ")";
                        if (!execMustAffect(insProc)) {
                            log("ERRO", "Falha ao inserir cons_proc (con_id=" + conId + ")");
                            return false;
                        }
                    }
                }
            }
        }

        log("OK", "Agenda gravada para den=" + denId + " em " + data);
        return true;
    }

    private int getConIdInserido(int denId, String dataISO, int sequencia) {
        int conId = -1;
        String sql =
                "SELECT con_id FROM consulta " +
                        "WHERE den_id=" + denId + " AND con_data='" + dataISO + "' AND con_horario=" + sequencia +
                        " ORDER BY con_id DESC LIMIT 1";
        try {
            java.sql.ResultSet rs = query(sql);
            if (rs.next()) conId = rs.getInt("con_id");
            System.out.println("[DEBUG] con_id recuperado = " + conId);
        } catch (Exception e) {
            System.out.println("[ERRO/QUERY] " + sql);
            e.printStackTrace();
        }
        return conId;
    }


}

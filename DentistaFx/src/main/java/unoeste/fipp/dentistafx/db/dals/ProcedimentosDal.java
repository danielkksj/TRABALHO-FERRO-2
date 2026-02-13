package unoeste.fipp.dentistafx.db.dals;

import unoeste.fipp.dentistafx.db.entities.Procedimentos;
import unoeste.fipp.dentistafx.db.util.IDAL;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProcedimentosDal implements IDAL<Procedimentos> {

    @Override
    public boolean gravar(Procedimentos entidade) {
        String sql  = """
                INSERT INTO procedimento (pro_desc, pro_tempo, pro_valor)
                VALUES ('#1', #2, #3)""";
        sql = sql.replace("#1", entidade.getDesc());
        sql = sql.replace("#2", String.format("%.0f", entidade.getTempo()));
        sql = sql.replace("#3", String.format(Locale.US, "%.2f", entidade.getValor()));
        return SingletonDB.getConexao().manipular(sql);
    }

    @Override
    public boolean alterar(Procedimentos entidade) {
        String sql = """
                UPDATE procedimento SET pro_desc = '#1', pro_tempo = #2, pro_valor = #3
                WHERE pro_id = #4""";
        sql = sql.replace("#1", entidade.getDesc());
        sql = sql.replace("#2", String.format("%.0f", entidade.getTempo()));
        sql = sql.replace("#3", String.format(Locale.US, "%.2f", entidade.getValor()));
        sql = sql.replace("#4", String.format("%d", entidade.getId()));
        return SingletonDB.getConexao().manipular(sql);
    }

    @Override
    public boolean apagar(Procedimentos entidade) {
        return SingletonDB.getConexao().manipular("DELETE FROM procedimento WHERE pro_id = " + entidade.getId());
    }

    @Override
    public Procedimentos get(int id) {
        Procedimentos procedimentos = null;
        String sql = "SELECT * FROM procedimento WHERE pro_id = " + id;
        ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
        try{
            if(resultSet.next()){
                procedimentos = new Procedimentos(resultSet.getInt("pro_id"), resultSet.getString("pro_desc"),
                        resultSet.getDouble("pro_tempo"),
                        resultSet.getDouble("pro_valor"));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return procedimentos;
    }

    @Override
    public List<Procedimentos> get(String filtro) {
        List<Procedimentos> procedimentosList = new ArrayList<>();
        String sql = "SELECT * FROM procedimento";
        if(!filtro.isEmpty())
            sql += " WHERE " + filtro;
        ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
        try{
            while(resultSet.next()){
                Procedimentos procedimentos = new Procedimentos(resultSet.getInt("pro_id"),
                        resultSet.getString("pro_desc"),
                        resultSet.getDouble("pro_tempo"),
                        resultSet.getDouble("pro_valor"));
                procedimentosList.add(procedimentos);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return procedimentosList;
    }
}

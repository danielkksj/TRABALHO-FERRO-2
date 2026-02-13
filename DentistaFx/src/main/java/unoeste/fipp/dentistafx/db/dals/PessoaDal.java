package unoeste.fipp.dentistafx.db.dals;

import unoeste.fipp.dentistafx.db.entities.*;
import unoeste.fipp.dentistafx.db.util.IDAL;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PessoaDal implements IDAL<Pessoa> {

    @Override
    public boolean gravar(Pessoa entidade) {
        String sql = "";
        if(entidade instanceof Paciente){
            sql = """
                    INSERT INTO paciente(
                    	pac_cpf, pac_nome, pac_cep, pac_rua, pac_numero, pac_bairro, pac_cidade, pac_uf, pac_fone, pac_email, pac_histo)
                    	VALUES ('#1', '#2', '#3', '#4', '#5', '#6', '#7', '#8', '#9', '#A', '#B');""";
            sql = sql.replace("#1",((Paciente) entidade).getCpf());
            sql = sql.replace("#2",((Paciente) entidade).getNome());
            sql = sql.replace("#3",((Paciente) entidade).getCep());
            sql = sql.replace("#4",((Paciente) entidade).getRua());
            sql = sql.replace("#5",((Paciente) entidade).getNumero());
            sql = sql.replace("#6",((Paciente) entidade).getBairro());
            sql = sql.replace("#7",((Paciente) entidade).getCidade());
            sql = sql.replace("#8",((Paciente) entidade).getUf());
            sql = sql.replace("#9",((Paciente) entidade).getFone());
            sql = sql.replace("#A",((Paciente) entidade).getEmail());
            sql = sql.replace("#B",((Paciente) entidade).getHistorico());
        } else if (entidade instanceof Dentista) {
            sql = """
                    INSERT INTO dentista(den_nome, den_cro, den_fone, den_email)
                    VALUES ('#1', #2, '#3', '#4')""";
            sql = sql.replace("#1",((Dentista) entidade).getNome());
            sql = sql.replace("#2","" + ((Dentista) entidade).getCro());
            sql = sql.replace("#3",((Dentista) entidade).getFone());
            sql = sql.replace("#4",((Dentista) entidade).getEmail());
        } else if (entidade instanceof Usuario) {
            sql = """
                    INSERT INTO usuario(uso_nome, uso_nivel, uso_senha)
                    VALUES ('#1', #2, '#3')""";
            sql = sql.replace("#1", entidade.getNome());
            sql = sql.replace("#2", "" + ((Usuario) entidade).getNivel());
            sql = sql.replace("#3", ((Usuario) entidade).getSenha());
        }
        //else para Usuario
        return SingletonDB.getConexao().manipular(sql);
    }

    @Override
    public boolean alterar(Pessoa entidade) {
        String sql = "";
        if(entidade instanceof Paciente)
        {
            sql = """
                    UPDATE paciente SET pac_cpf = '#1', pac_nome = '#2', pac_cep = '#3', pac_rua = '#4', pac_numero = '#5', pac_bairro = '#6', pac_cidade = '#7', pac_uf = '#8', pac_fone = '#9', pac_email = '#A', pac_histo = '#B'
                     WHERE pac_id = '#0'""";
            sql = sql.replace("#0","" + entidade.getId());
            sql = sql.replace("#1", ((Paciente) entidade).getCpf());
            sql = sql.replace("#2", ((Paciente) entidade).getNome());
            sql = sql.replace("#3", ((Paciente) entidade).getCep());
            sql = sql.replace("#4", ((Paciente) entidade).getRua());
            sql = sql.replace("#5", ((Paciente) entidade).getNumero());
            sql = sql.replace("#6", ((Paciente) entidade).getBairro());
            sql = sql.replace("#7", ((Paciente) entidade).getCidade());
            sql = sql.replace("#8", ((Paciente) entidade).getUf());
            sql = sql.replace("#9", ((Paciente) entidade).getFone());
            sql = sql.replace("#A", ((Paciente) entidade).getEmail());
            sql = sql.replace("#B", ((Paciente) entidade).getHistorico());
        } else if (entidade instanceof Dentista) {
            sql = """
                    UPDATE dentista SET den_nome = '#1', den_cro = #2, den_fone = '#3', den_email = '#4'
                    WHERE den_id = #5""";
            sql = sql.replace("#1", entidade.getNome());
            sql = sql.replace("#2", ""+((Dentista) entidade).getCro());
            sql = sql.replace("#3", ((Dentista) entidade).getFone());
            sql = sql.replace("#4", ((Dentista) entidade).getEmail());
            sql = sql.replace("#5", "" + entidade.getId());
        } else if (entidade instanceof Usuario) {
            sql = """
                    UPDATE usuario SET uso_nome = '#1', uso_nivel = #2, uso_senha = '#3'
                    WHERE uso_id = #4""";
            sql = sql.replace("#1", entidade.getNome());
            sql = sql.replace("#2","" + ((Usuario) entidade).getNivel());
            sql = sql.replace("#3", ((Usuario) entidade).getSenha());
            sql = sql.replace("#4", "" + entidade.getId());
        }
        return SingletonDB.getConexao().manipular(sql);
    }

    @Override
    public boolean apagar(Pessoa entidade) {
        String sql = "";
        if(entidade instanceof Paciente)
        {
            sql = """
                    DELETE FROM paciente WHERE pac_id = #1""";
            sql = sql.replace("#1", "" + entidade.getId());
        } else if (entidade instanceof Dentista) {
            sql = """
                   DELETE FROM dentista WHERE den_id = #1""";
            sql = sql.replace("#1", "" + entidade.getId());
        } else if (entidade instanceof Usuario) {
            sql = """
                   DELETE FROM usuario WHERE uso_id = #1""";
            sql = sql.replace("#1","" + entidade.getId());
        }
        return SingletonDB.getConexao().manipular(sql);
    }

    @Override
    public Pessoa get(int id) {
        Pessoa pessoa = null;

        // Tenta primeiro na tabela PACIENTE
        String sqlPac = "SELECT * FROM paciente WHERE pac_id = " + id;
        ResultSet rs = SingletonDB.getConexao().consultar(sqlPac);
        try {
            if (rs.next()) {
                return new Paciente(
                        rs.getInt("pac_id"),
                        rs.getString("pac_nome"),
                        rs.getString("pac_cpf"),
                        rs.getString("pac_cep"),
                        rs.getString("pac_cidade"),
                        rs.getString("pac_bairro"),
                        rs.getString("pac_numero"),
                        rs.getString("pac_rua"),
                        rs.getString("pac_uf"),
                        rs.getString("pac_email"),
                        rs.getString("pac_fone"),
                        rs.getString("pac_histo")
                );
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Tenta na tabela DENTISTA
        String sqlDen = "SELECT * FROM dentista WHERE den_id = " + id;
        rs = SingletonDB.getConexao().consultar(sqlDen);
        try {
            if (rs.next()) {
                return new Dentista(
                        rs.getInt("den_id"),
                        rs.getString("den_nome"),
                        rs.getInt("den_cro"),
                        rs.getString("den_fone"),
                        rs.getString("den_email")
                );
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Tenta na tabela USUARIO
        String sqlUsu = "SELECT * FROM usuario WHERE uso_id = " + id;
        rs = SingletonDB.getConexao().consultar(sqlUsu);
        try {
            if (rs.next()) {
                return new Usuario(
                        rs.getInt("uso_id"),
                        rs.getString("uso_nome"),
                        rs.getInt("uso_nivel"),
                        rs.getString("uso_senha")
                );
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return null; // não encontrou em nenhuma tabela
    }

    @Override
    public List<Pessoa> get(String filtro) {
        return List.of();
    }

    public List<Pessoa> get(String filtro, Pessoa pessoa) {
        List<Pessoa> pessoaList = new ArrayList<>();
        if(pessoa instanceof Paciente)
        {
            String sql = "SELECT * FROM paciente";
            if(!filtro.isEmpty())
                sql += " WHERE " + filtro;
            ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
            try{
                while(resultSet.next()){
                    Paciente paciente = new Paciente(
                            resultSet.getInt("pac_id"),
                            resultSet.getString("pac_nome"),
                            resultSet.getString("pac_cpf"),
                            resultSet.getString("pac_cep"),
                            resultSet.getString("pac_cidade"),
                            resultSet.getString("pac_bairro"),
                            resultSet.getString("pac_numero"),
                            resultSet.getString("pac_rua"),
                            resultSet.getString("pac_uf"),
                            resultSet.getString("pac_email"),
                            resultSet.getString("pac_fone"),
                            resultSet.getString("pac_histo")
                            );
                    pessoaList.add(paciente);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if (pessoa instanceof Dentista) {
            String sql = "SELECT * FROM dentista";
            if(!filtro.isEmpty())
                sql += " WHERE " + filtro;
            ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
            try{
                while(resultSet.next()){
                    Dentista dentista = new Dentista(
                            resultSet.getInt("den_id"),
                            resultSet.getString("den_nome"),
                            resultSet.getInt("den_cro"),
                            resultSet.getString("den_fone"),
                            resultSet.getString("den_email")
                    );
                    pessoaList.add(dentista);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if (pessoa instanceof Usuario) {
            String sql = "SELECT * FROM usuario";
            if(!filtro.isEmpty())
                sql += " WHERE " + filtro;
            ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
            try{
                while(resultSet.next()){
                    Usuario usuario = new Usuario(
                            resultSet.getInt("uso_id"),
                            resultSet.getString("uso_nome"),
                            resultSet.getInt("uso_nivel"),
                            resultSet.getString("uso_senha")
                    );
                    pessoaList.add(usuario);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        //demais entidades herança de pessoa
        return pessoaList;
    }

    public int verificarUsuario(Pessoa entidade) {
        String sql = "";
        int nivel = 0;
        if(entidade instanceof Usuario)
        {
            sql = """
                    SELECT uso_nivel FROM usuario WHERE uso_nome = '#1' AND uso_senha = '#2'""";
            sql = sql.replace("#1", entidade.getNome());
            sql = sql.replace("#2", ((Usuario) entidade).getSenha());
            ResultSet resultSet = SingletonDB.getConexao().consultar(sql);
            try {
                if(resultSet.next())
                {
                    nivel = resultSet.getInt("uso_nivel");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        return nivel;
    }
}

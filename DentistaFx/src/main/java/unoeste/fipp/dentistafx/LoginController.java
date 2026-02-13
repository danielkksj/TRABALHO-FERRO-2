package unoeste.fipp.dentistafx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.entities.Usuario;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import java.io.IOException;
import java.sql.ResultSet;

public class LoginController {

    public Label lbNaoEncon;
    @FXML
    private PasswordField tfSenha;

    @FXML
    private TextField tfUsuario;

    @FXML
    void onCancelar(ActionEvent event) {
        tfUsuario.getScene().getWindow().hide();
    }

    @FXML
    void onEntrar(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        FXMLLoader fxmlLoader;
        Scene scene;
        boolean naoEncontrado = false;
        String fxml = "";
        String title = "";
        int nivel;
        Pessoa pessoa = new Usuario(
                tfUsuario.getText(),
                tfSenha.getText()
        );
        nivel = verificarUsuario(pessoa);
        switch (nivel)
        {
            case 1:
                tfUsuario.getScene().getWindow().hide();
                fxml = "menu-view.fxml";
                title = "Admin:";
                break;
            case 2:
                tfUsuario.getScene().getWindow().hide();
                fxml = "agendamento-view.fxml";
                title = "Secretaria: ";
                break;
            case 3:
                tfUsuario.getScene().getWindow().hide();
                fxml = "atendimento-view.fxml";
                title = "Dentista: ";
                break;
            default:
                naoEncontrado = true;
                lbNaoEncon.setVisible(true);
                break;
        }
        if(!naoEncontrado)
        {
            fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource(fxml));
            scene = new Scene(fxmlLoader.load());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        }
    }

    private int verificarUsuario(Pessoa entidade) {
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

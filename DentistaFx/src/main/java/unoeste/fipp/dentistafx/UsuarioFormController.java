package unoeste.fipp.dentistafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.entities.Usuario;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import java.net.URL;
import java.util.ResourceBundle;

public class UsuarioFormController implements Initializable {

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfNivel;

    @FXML
    private TextField tfNome;

    @FXML
    private TextField tfSenha;

    @FXML
    void onCancelar(ActionEvent event) {
        tfId.getScene().getWindow().hide();
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        PessoaDal dal = new PessoaDal();
        Pessoa pessoa = new Usuario(
                tfNome.getText(),
                Integer.parseInt(tfNivel.getText()),
                tfSenha.getText()
        );
        if(!tfId.getText().isEmpty())
        {
            pessoa.setId(Integer.parseInt(tfId.getText()));
            if(dal.alterar(pessoa))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Usuario Alterado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao alterar o Usuario");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        else
        {
            if(dal.gravar(pessoa))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Usuario Adicionado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao adicionar o Usuario");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        tfId.getScene().getWindow().hide();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Platform.runLater(() -> {
            tfNome.requestFocus();
        });
        if(UsuarioTableController.pessoa != null)
        {
            Usuario pessoa = (Usuario) UsuarioTableController.pessoa;
            tfId.setText("" + pessoa.getId());
            tfNome.setText(pessoa.getNome());
            tfNivel.setText("" + pessoa.getNivel());
            tfSenha.setText(pessoa.getSenha());
        }
    }
}

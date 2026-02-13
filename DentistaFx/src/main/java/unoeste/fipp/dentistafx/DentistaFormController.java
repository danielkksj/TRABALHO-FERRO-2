package unoeste.fipp.dentistafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.Dentista;
import unoeste.fipp.dentistafx.db.entities.Paciente;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.utils.MaskFieldUtil;

import java.net.URL;
import java.util.ResourceBundle;

public class DentistaFormController implements Initializable {

    public TextField tfCro;
    @FXML
    private TextField tfEmail;

    @FXML
    private TextField tfFone;

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfNome;

    @FXML
    void onCancelar(ActionEvent event) {
        tfId.getScene().getWindow().hide();
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        PessoaDal dal = new PessoaDal();
        Pessoa pessoa = new Dentista(
                tfNome.getText(),
                Integer.parseInt(tfCro.getText()),
                tfFone.getText(),
                tfEmail.getText()
        );
        if(!tfId.getText().isEmpty())
        {
            pessoa.setId(Integer.parseInt(tfId.getText()));
            if(dal.alterar(pessoa))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Dentista Alterado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao alterar o Dentista");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        else
        {
            if(dal.gravar(pessoa))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Dentista Adicionado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao adicionar o Dentista");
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
        if(DentistaTableController.pessoa != null)
        {
            Dentista pessoa = (Dentista) DentistaTableController.pessoa;
            tfId.setText("" + pessoa.getId());
            tfNome.setText(pessoa.getNome());
            tfCro.setText("" + pessoa.getCro());
            tfEmail.setText(pessoa.getEmail());
            tfFone.setText(pessoa.getFone());

        }
    }
}

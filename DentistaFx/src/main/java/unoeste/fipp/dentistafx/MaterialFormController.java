package unoeste.fipp.dentistafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import unoeste.fipp.dentistafx.db.dals.MaterialDal;
import unoeste.fipp.dentistafx.db.entities.Material;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.utils.MaskFieldUtil;

import java.net.URL;
import java.util.ResourceBundle;

public class MaterialFormController implements Initializable {

    @FXML
    private TextField tfDesc;

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfPreco;

    @FXML
    void onCancelar(ActionEvent event) {
        tfPreco.getScene().getWindow().hide();
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        MaterialDal dal = new MaterialDal();
        Material material = new Material(tfDesc.getText(), Double.parseDouble(tfPreco.getText().replace(',', '.')));
        if(!tfId.getText().isEmpty())
        {
            //alterar
            material.setId(Integer.parseInt(tfId.getText()));
            if(dal.alterar(material))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Material Alterado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao alterar o Material");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        else
        {
            //novo material
            //verificar se deu certo para gravar
            if(dal.gravar(material))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Material Adicionado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao Adicionar o Material");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        tfDesc.getScene().getWindow().hide();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        MaskFieldUtil.monetaryField(tfPreco);
        Platform.runLater(() -> {
            tfDesc.requestFocus();
        });
        if(MaterialTableController.material != null)
        {
            Material material = MaterialTableController.material;
            tfId.setText("" + material.getId());
            tfDesc.setText(material.getDescricao());
            tfPreco.setText(String.format("%.2f", material.getValor()));
        }
    }
}

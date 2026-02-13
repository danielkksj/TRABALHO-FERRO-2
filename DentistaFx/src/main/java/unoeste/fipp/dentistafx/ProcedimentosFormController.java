package unoeste.fipp.dentistafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import unoeste.fipp.dentistafx.db.dals.ProcedimentosDal;
import unoeste.fipp.dentistafx.db.entities.Procedimentos;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.utils.MaskFieldUtil;

import java.net.URL;
import java.util.ResourceBundle;

public class ProcedimentosFormController implements Initializable {

    @FXML
    private TextField tfDesc;

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfTempo;

    @FXML
    private TextField tfValor;

    @FXML
    void onCancelar(ActionEvent event) {
        tfId.getScene().getWindow().hide();
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        ProcedimentosDal dal = new ProcedimentosDal();
        Procedimentos procedimentos = new Procedimentos(tfDesc.getText(), Double.parseDouble(tfTempo.getText().replace(',', '.')), Double.parseDouble(tfValor.getText().replace(',', '.')));
        if(!tfId.getText().isEmpty())
        {
            procedimentos.setId(Integer.parseInt(tfId.getText()));
            if(dal.alterar(procedimentos)){
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Procedimento Alterado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao Alterar o Procedimento");
                alert.setContentText(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        else
        {
            if(dal.gravar(procedimentos)){
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Procedimento Adicionado com Sucesso");
                alert.showAndWait();
            }
            else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao Adicionar o Procedimento");
                alert.setContentText(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        tfId.getScene().getWindow().hide();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        MaskFieldUtil.monetaryField(tfValor);
        MaskFieldUtil.numericField(tfTempo);
        Platform.runLater(() -> {
            tfDesc.requestFocus();
        });
        if(ProcedimentosTableController.procedimentos != null)
        {
            Procedimentos procedimentos = ProcedimentosTableController.procedimentos;
            tfId.setText("" + procedimentos.getId());
            tfDesc.setText(procedimentos.getDesc());
            tfTempo.setText(String.format("%.2f", procedimentos.getTempo()));
            tfValor.setText(String.format("%.2f", procedimentos.getValor()));
        }
    }
}

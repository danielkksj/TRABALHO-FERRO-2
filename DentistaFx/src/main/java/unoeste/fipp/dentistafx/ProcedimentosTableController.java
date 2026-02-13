package unoeste.fipp.dentistafx;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import unoeste.fipp.dentistafx.db.dals.ProcedimentosDal;
import unoeste.fipp.dentistafx.db.entities.Procedimentos;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ProcedimentosTableController implements Initializable {

    @FXML
    private TableColumn<Procedimentos, String> colDesc;

    @FXML
    private TableColumn<Procedimentos, Integer> colId;

    @FXML
    private TableColumn<Procedimentos, Double> colTempo;

    @FXML
    private TableColumn<Procedimentos, Double> colValor;

    @FXML
    private TableView<Procedimentos> tableView;

    @FXML
    private TextField tfFiltro;

    public static Procedimentos procedimentos = null;

    @FXML
    void onFiltrar(KeyEvent event) {
        carregarTabela("pro_desc LIKE '%" + tfFiltro.getText() + "%'");
    }




    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("desc"));
        colTempo.setCellValueFactory(new PropertyValueFactory<>("tempo"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        carregarTabela("");
    }

    private void carregarTabela(String filtro){
        ProcedimentosDal dal = new ProcedimentosDal();
        List<Procedimentos> procedimentosList = dal.get(filtro);
        tableView.setItems(FXCollections.observableArrayList(procedimentosList));
    }

    public void onNovoProcedimento(ActionEvent actionEvent) throws IOException{
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("procedimentos-form-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Adicionar Procedimento");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        carregarTabela("");
    }

    public void onExcluir(ActionEvent actionEvent) {
        ProcedimentosDal dal = new ProcedimentosDal();
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            if(JOptionPane.showConfirmDialog(null, "Deseja Apagar?") == JOptionPane.YES_OPTION)
            {
                if(!dal.apagar(tableView.getSelectionModel().getSelectedItem()))
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Erro ao apagar o Procedimento");
                    alert.setContentText(SingletonDB.getConexao().getMensagemErro());
                    alert.showAndWait();
                }
                carregarTabela("");
            }

        }
    }

    public void onAlterar(ActionEvent actionEvent) throws IOException {
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            procedimentos = tableView.getSelectionModel().getSelectedItem();
            Stage stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("procedimentos-form-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Alterar Procedimento");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            carregarTabela("");
        }
        procedimentos = null;
    }

    public void onFechar(ActionEvent actionEvent) {
        tfFiltro.getScene().getWindow().hide();
    }
}

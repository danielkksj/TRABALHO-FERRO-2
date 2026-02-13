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
import unoeste.fipp.dentistafx.db.dals.MaterialDal;
import unoeste.fipp.dentistafx.db.entities.Material;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import javax.swing.*;
import java.io.IOException;
import java.lang.classfile.attribute.SignatureAttribute;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MaterialTableController implements Initializable {

    @FXML
    private TableColumn<Material, String> colDesc;

    @FXML
    private TableColumn<Material, Integer> colId;

    @FXML
    private TableColumn<Material, Double> colPreco;

    @FXML
    private TableView<Material> tableView;

    @FXML
    private TextField tfFiltro;

    public static Material material = null;

    @FXML
    void onAlterar(ActionEvent event) throws IOException{
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            material = tableView.getSelectionModel().getSelectedItem();
            Stage stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("material-form-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Alterar Material");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            carregarTabela("");
        }
        material = null;
    }

    @FXML
    void onApagar(ActionEvent event) {
        MaterialDal dal = new MaterialDal();
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            if(JOptionPane.showConfirmDialog(null, "Deseja Apagar esse Material ?") == JOptionPane.YES_OPTION)
                if(!dal.apagar(tableView.getSelectionModel().getSelectedItem()))
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Erro ao apagar o material");
                    alert.setContentText(SingletonDB.getConexao().getMensagemErro());
                    alert.showAndWait();
                }
            carregarTabela("");
        }
    }

    @FXML
    void onFechar(ActionEvent event) {
        tfFiltro.getScene().getWindow().hide();
    }

    @FXML
    void onFiltrar(KeyEvent event) {
        carregarTabela("mat_desc LIKE '%" + tfFiltro.getText() + "%'");
    }

    @FXML
    void onNovoMaterial(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("material-form-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Adicionar Material");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        carregarTabela("");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); //como está na classe Material
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colPreco.setCellValueFactory(new PropertyValueFactory<>("valor"));
        carregarTabela("");
    }

    private void carregarTabela(String filtro) {
        MaterialDal dal = new MaterialDal();
        List<Material> materialList = dal.get(filtro);
        tableView.setItems(FXCollections.observableArrayList(materialList));
    }
}

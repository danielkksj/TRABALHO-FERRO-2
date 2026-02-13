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
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.Dentista;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DentistaTableController implements Initializable {

    public TableColumn colEmail;
    @FXML
    private TableColumn<Pessoa, Integer> colCro;

    @FXML
    private TableColumn<Pessoa, String> colFone;

    @FXML
    private TableColumn<Pessoa, Integer> colId;

    @FXML
    private TableColumn<Pessoa, String> colNome;

    @FXML
    private TableView<Pessoa> tableView;

    @FXML
    private TextField tfFiltro;

    public static Pessoa pessoa = null;

    @FXML
    void onAlterar(ActionEvent event) throws IOException{
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            pessoa = tableView.getSelectionModel().getSelectedItem();
            Stage stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("dentista-form-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Alterar Dentista");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            carregarTabela("");
        }
        pessoa = null;
    }

    @FXML
    void onApagar(ActionEvent event) {
        PessoaDal dal = new PessoaDal();
        if(tableView.getSelectionModel().getSelectedIndex() != -1)
        {
            if(JOptionPane.showConfirmDialog(null, "Deseja Apagar esse Dentista ?") == JOptionPane.YES_OPTION)
                if(!dal.apagar(tableView.getSelectionModel().getSelectedItem()))
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Erro ao apagar o Dentista!");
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
        carregarTabela("den_nome LIKE '%" + tfFiltro.getText() + "%'");
    }

    @FXML
    void onNovo(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("dentista-form-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Adicionar Dentista");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        carregarTabela("");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); //como está na classe Detista
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCro.setCellValueFactory(new PropertyValueFactory<>("cro"));
        colFone.setCellValueFactory(new PropertyValueFactory<>("fone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        carregarTabela("");
    }

    private void carregarTabela(String filtro) {
        PessoaDal dal = new PessoaDal();
        List<Pessoa> pessoaList = dal.get(filtro, new Dentista());
        tableView.setItems(FXCollections.observableArrayList(pessoaList));
    }
}

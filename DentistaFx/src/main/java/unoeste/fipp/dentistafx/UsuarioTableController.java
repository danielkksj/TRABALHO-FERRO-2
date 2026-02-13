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
import unoeste.fipp.dentistafx.db.entities.Paciente;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.entities.Usuario;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import javax.swing.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class UsuarioTableController implements Initializable {

    @FXML
    private TableColumn<Pessoa, Integer> colId;

    @FXML
    private TableColumn<Pessoa, Integer> colNivel;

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
            FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("usuario-form-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Adicionar Usuário");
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
            if(JOptionPane.showConfirmDialog(null, "Deseja Apagar esse Usuario ?") == JOptionPane.YES_OPTION)
                if(!dal.apagar(tableView.getSelectionModel().getSelectedItem()))
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Erro ao apagar o Usuario");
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
        carregarTabela("uso_nome LIKE '%" + tfFiltro.getText() + "%'");
    }

    @FXML
    void onNovo(ActionEvent event) throws IOException{
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource("usuario-form-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Adicionar Usuario");
        stage.setScene(scene);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        carregarTabela("");
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNivel.setCellValueFactory(new PropertyValueFactory<>("nivel"));
        carregarTabela("");
    }

    private void carregarTabela(String filtro) {
        PessoaDal dal = new PessoaDal();
        List<Pessoa> pessoaList = dal.get(filtro, new Usuario());
        tableView.setItems(FXCollections.observableArrayList(pessoaList));
    }
}


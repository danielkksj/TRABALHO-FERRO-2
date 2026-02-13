package unoeste.fipp.dentistafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import org.json.JSONObject;
import unoeste.fipp.dentistafx.db.dals.PessoaDal;
import unoeste.fipp.dentistafx.db.entities.Paciente;
import unoeste.fipp.dentistafx.db.entities.Pessoa;
import unoeste.fipp.dentistafx.db.util.SingletonDB;
import unoeste.fipp.dentistafx.utils.MaskFieldUtil;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ResourceBundle;

public class PacienteFormController implements Initializable {

    public TextField tfBairro;
    public TextField tfNum;
    public TextField tfUf;
    public TextField tfEmail;
    public TextField tfFone;
    public TextField tfHist;
    @FXML
    private TextField tfCep;

    @FXML
    private TextField tfCpf;

    @FXML
    private TextField tfCidade;

    @FXML
    private TextField tfId;

    @FXML
    private TextField tfNome;

    @FXML
    private TextField tfRua;

    @FXML
    void onBuscarCep(KeyEvent event) {
        if(tfCep.getText().length() == 9)
        {
            String json = consultaCep(tfCep.getText(), "json");
            JSONObject jsonObject = new JSONObject(json);
            tfRua.setText(jsonObject.getString("logradouro"));
            tfCidade.setText(jsonObject.getString("localidade"));
            tfBairro.setText(jsonObject.getString("bairro"));
            tfUf.setText(jsonObject.getString("uf"));
        }

    }

    @FXML
    void onCancelar(ActionEvent event) {
        tfId.getScene().getWindow().hide();
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        PessoaDal dal = new PessoaDal();
        Pessoa pessoa = new Paciente(tfNome.getText(),
                tfCpf.getText(),
                tfCep.getText(),
                tfCidade.getText(),
                tfBairro.getText(),
                tfNum.getText(),
                tfRua.getText(),
                tfUf.getText(),
                tfEmail.getText(),
                tfFone.getText(),
                tfHist.getText());
        if(!tfId.getText().isEmpty())
        {
            pessoa.setId(Integer.parseInt(tfId.getText()));
            if(dal.alterar(pessoa))
            {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Paciente Alterado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao alterar o paciente");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        else
        {
            if(dal.gravar(pessoa)){
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setHeaderText("Paciente Adicionado com Sucesso");
                alert.showAndWait();
            }
            else
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Erro ao adicionar o paciente");
                System.out.println(SingletonDB.getConexao().getMensagemErro());
                alert.showAndWait();
            }
        }
        tfId.getScene().getWindow().hide();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        MaskFieldUtil.cpfField(tfCpf);
        MaskFieldUtil.cepField(tfCep);
        Platform.runLater(() -> {
            tfNome.requestFocus();
        });
        if (PacienteTableController.pessoa != null) {
            Paciente pessoa = (Paciente) PacienteTableController.pessoa;
            tfId.setText("" + pessoa.getId());
            tfNome.setText(pessoa.getNome());
            tfCpf.setText(pessoa.getCpf());
            tfCep.setText(pessoa.getCep());
            tfRua.setText(pessoa.getRua());
            tfBairro.setText(pessoa.getBairro());
            tfCidade.setText(pessoa.getCidade());
            tfUf.setText(pessoa.getUf());
            tfNum.setText(pessoa.getNumero());
            tfEmail.setText(pessoa.getEmail());
            tfFone.setText(pessoa.getFone());
            tfHist.setText(pessoa.getHistorico());
        }
    }

    public static String consultaCep(String cep, String formato)
    {
        StringBuffer dados = new StringBuffer();
        try {
            URL url = new URL("https://viacep.com.br/ws/"+ cep + "/"+formato+"/");
            URLConnection con = url.openConnection();
            con.setDoInput(true);
            con.setDoOutput(true);
            con.setAllowUserInteraction(false);
            InputStream in = con.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String s = "";
            while (null != (s = br.readLine()))
                dados.append(s);
            br.close();
        } catch (Exception ex) {
            System.out.println(ex);
        }
        return dados.toString();
    }
}

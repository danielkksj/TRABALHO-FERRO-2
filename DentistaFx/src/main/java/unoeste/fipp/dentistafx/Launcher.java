package unoeste.fipp.dentistafx;

import javafx.application.Application;
import unoeste.fipp.dentistafx.db.util.SingletonDB;

import javax.swing.*;

public class Launcher {
    public static void main(String[] args) {
        if(!SingletonDB.conectar()){
            int op = JOptionPane.showConfirmDialog(null,
                    "Problemas ao conecatar com o banco: \n" +
                    SingletonDB.getConexao().getMensagemErro() + "\nDeseja Criar a Base de Dados?");
            if(op == JOptionPane.YES_OPTION){
                if(SingletonDB.criarBD("sisdentaldb"))
                {
                    if(SingletonDB.criarTabelas("sisdentaldb.sql", "sisdentaldb"))
                    {
                        JOptionPane.showMessageDialog(null, "Base de Dados Restaurada\nInicie o sistema novamente");
                    }
                }
            }
        }
        else
            Application.launch(DentalFXApplication.class, args);
    }
}

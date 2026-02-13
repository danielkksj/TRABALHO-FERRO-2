package unoeste.fipp.dentistafx.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class Seguranca {
    public static boolean backup(String arquivo, String database) throws Exception {
        {
            final ArrayList<String> comandos = new ArrayList();
            comandos.add("bdutil/pg_dump.exe");
            comandos.add("--host");
            comandos.add("localhost"); //ou  comandos.add("192.168.0.1");
            comandos.add("--port");
            comandos.add("5432");
            comandos.add("--username");
            comandos.add("postgres");
            comandos.add("--format");
            comandos.add("plain");
            comandos.add("--blobs");
            comandos.add("--verbose");
            comandos.add("--file");
            //comandos.add("bdutil/"+arquivo);
            comandos.add(arquivo);
            comandos.add(database);
            ProcessBuilder pb = new ProcessBuilder(comandos);
            pb.environment().put("PGPASSWORD", "postgres123");
            String lines = "";
            try {
                final Process process = pb.start();
                final BufferedReader r = new BufferedReader(
                        new InputStreamReader(process.getErrorStream()));
                String line = r.readLine();
                while (line != null) {
                    lines += line + "\n";
                    System.err.println(line);
                    line = r.readLine();
                }
                r.close();
                process.waitFor();
                process.destroy();
                //JOptionPane.showMessageDialog(null,"Backup realizado com sucesso!");
                TextArea textArea = new TextArea(lines);
                textArea.setEditable(false); // Make it read-only
                textArea.setWrapText(true); // Enable text wrapping

                ScrollPane scrollPane = new ScrollPane(textArea);
                scrollPane.setFitToWidth(true);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setHeaderText("Backup realizado com sucesso!");
                alert.getDialogPane().setExpandableContent(scrollPane);
                alert.showAndWait();
                return true;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Erro na realização do backup.");
                return false;
            }
        }
    }

    public static boolean restore(String arquivo, String database) throws Exception {
        final ArrayList<String> comandos = new ArrayList<>();
        // executável do psql (na mesma pasta do pg_dump)
        comandos.add("bdutil/pg_restore.exe");
        comandos.add("--host");
        comandos.add("localhost");
        comandos.add("--port");
        comandos.add("5432");
        comandos.add("--username");
        comandos.add("postgres");
        comandos.add("--dbname");
        comandos.add(database);
        comandos.add("--file");
        comandos.add(arquivo); // caminho completo do .sql escolhido no FileChooser

        ProcessBuilder pb = new ProcessBuilder(comandos);
        pb.environment().put("PGPASSWORD", "postgres123");

        String lines = "";
        try {
            final Process process = pb.start();

            // lê saída de erro (onde o psql geralmente escreve o log)
            final BufferedReader r = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()));
            String line = r.readLine();
            while (line != null) {
                lines += line + "\n";
                System.err.println(line);
                line = r.readLine();
            }
            r.close();

            process.waitFor();
            process.destroy();

            // mostra o log em uma janela expansível
            TextArea textArea = new TextArea(lines);
            textArea.setEditable(false);
            textArea.setWrapText(true);

            ScrollPane scrollPane = new ScrollPane(textArea);
            scrollPane.setFitToWidth(true);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Restore realizado com sucesso!");
            alert.getDialogPane().setExpandableContent(scrollPane);
            alert.showAndWait();

            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro na realização do restore.");
            return false;
        }
    }
}
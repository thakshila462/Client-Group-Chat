package lk.ijse.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class MultiClientController {
    public Button ssss;
    public TextField userName;
    private Socket socket;
    private PrintWriter out;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;

    public void initializer() throws IOException {
//      ConnectServer();

    }

    @FXML
    private TextField PrtNumber;

    @FXML
    private TextArea chatArea;

    @FXML
    private Button sendMessage;

    @FXML
    private TextField serverIp;

    @FXML
    private TextField txtArea;

    @FXML
    private TextField userId;

    @FXML
    void ConnectServer(ActionEvent event) {
        String ip = serverIp.getText();
        int port;
        try {
            port = Integer.parseInt(PrtNumber.getText().trim());
        } catch (NumberFormatException e) {
            chatArea.appendText("Invalid port number,Can not Connect!\n");
            return;
        }

        String username = userName.getText();


        new Thread(() -> {
            try {
                socket = new Socket(ip, port);
                dataInputStream = new DataInputStream(socket.getInputStream());
                dataOutputStream = new DataOutputStream(socket.getOutputStream());
                Platform.runLater(() -> chatArea.appendText("Connected to Chat Room....!\n"));


            } catch (IOException e) {
                Platform.runLater(() -> chatArea.appendText("Could not connect to server.\n"));
            }
        }).start();


    }


    public void SendMessage(ActionEvent actionEvent) {
        Random rand = new Random();
        if (socket == null || socket.isClosed()) {
            chatArea.appendText("Can't connect....\n");
            return;
        }

        String message = txtArea.getText().trim();
        if (message.isEmpty()) return;

        try {
            dataOutputStream.writeUTF(message);
            dataInputStream.readUTF();
            dataOutputStream.flush();
            chatArea.appendText("User   "+rand.nextInt(100)+":  "+ message + "\n");
            txtArea.clear();

        } catch (IOException e) {
            chatArea.appendText("Failed to send message: " + e.getMessage() + "\n");
        }
    }
}

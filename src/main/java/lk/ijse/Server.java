package lk.ijse;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;



public class Server {

    private static final int PORT = 5000;
    private static final Set<ClientHandler> clientHandlers = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {

        System.out.println("Server Started with port " + PORT);

        new Thread(Server::clientSet).start();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {

                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("TEXT")) {
                    System.out.println("End");
                }
                broagcasts("Server : " + message,null);

            }
        }
    }

    private static void clientSet() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler1 = new ClientHandler(socket);
                clientHandlers.add(clientHandler1);
                new Thread(clientHandler1).start();
                System.out.println("joined new Client ");
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

//    broadcasts any receive message to all connected client
    public static void broagcasts(String message, ClientHandler handler) {
        for (ClientHandler client : clientHandlers) {
            if (client != handler) {
                client.sendMessage(message);

            }
        }
        System.out.println(message);
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;
        private final String clientName;

        ClientHandler(Socket socket) throws IOException {
            Random randomUser =new Random();
            this.socket = socket;
            this.input = new DataInputStream(socket.getInputStream());
            this.output = new DataOutputStream(socket.getOutputStream());
            this.clientName = "User  " + randomUser.nextInt(100);

            sendMessage(clientName);
            Server.broagcasts(clientName + "  : joined....", this);
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String message = input.readUTF();
                    System.out.println(clientName + ": " + message);
                    Server.broagcasts(clientName + ": " + message, this);
                }
            } catch (IOException e) {
                System.out.println( clientName + " disconnected...!");

            }
        }

        void sendMessage(String message) {
            try {
                output.writeUTF(message);
                output.flush();
            } catch (IOException e) {
                System.out.println("Can not send messages");
            }
        }
    }
}

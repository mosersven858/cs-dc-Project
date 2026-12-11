package at.ac.hcw.Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class PlayerClient implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        public static void main(String[] args) {
                Scanner scanner = new Scanner(System.in);
                System.out.println("Dein Name:");
                String name = scanner.nextLine();

                PlayerClient client = new PlayerClient();
                client.connect("localhost", 1234);
                client.send(name);

                Thread thread = new Thread(client);
                thread.start();

                System.out.println("Tippe 'bereit' zum Auslosen, dann darf der Ausgeloste 'start' tippen");
                while (scanner.hasNextLine()) {
                        String text = scanner.nextLine();
                        client.send(text);
                }
        }

        public void connect(String host, int port) {
                try {
                        socket = new Socket(host, port);
                        InputStreamReader reader = new InputStreamReader(socket.getInputStream());
                        in = new BufferedReader(reader);
                        out = new PrintWriter(socket.getOutputStream(), true);
                        System.out.println("Verbunden mit dem Server");
                } catch (IOException e) {
                        e.printStackTrace();
                }
        }

        public void send(String msg) {
                if (out != null) {
                        out.println(msg);
                }
        }

        @Override
        public void run() {
                if (in == null) {
                        return;
                }
                try {
                        String msg = in.readLine();
                        while (msg != null) {
                                System.out.println("Server: " + msg);
                                msg = in.readLine();
                        }
                } catch (IOException e) {
                        e.printStackTrace();
                }
        }
}
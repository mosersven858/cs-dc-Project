package at.ac.hcw.Server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameServer server;
    public String Name;

    private BufferedReader in;
    private PrintWriter out;

    public ClientHandler(Socket s, GameServer server) {
        this.socket = s;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            InputStreamReader reader = new InputStreamReader(socket.getInputStream());
            in = new BufferedReader(reader);
            out = new PrintWriter(socket.getOutputStream(), true);

            Name = in.readLine();

            boolean ok = server.join(this);
            if (!ok) {
                send("Beitritt nicht möglich: Spiel läuft schon oder Lobby ist voll");
                socket.close();
                return;
            }

            server.broadcast(Name + " ist beigetreten");

            String msg = in.readLine();
            while (msg != null) {
                if (msg.equals("bereit")) {
                    server.chooseStarter();
                } else if (msg.equals("start")) {
                    server.startGame(this);
                } else {
                    server.broadcast(Name + ": " + msg);
                }
                msg = in.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        server.leave(this);
        server.broadcast(Name + " hat das Spiel verlassen");
    }

    public void send(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }
}
package at.ac.hcw.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameServer {
    static final int MIN_PLAYERS = 2;
    static final int MAX_PLAYERS = 6;

    private List<ClientHandler> lobby = new ArrayList<>();
    private boolean started = false;
    private ClientHandler starter = null;
    private Random random = new Random();

    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.Start();
    }

    public void Start() {
        run(1234);
    }

    private void run(int port) {
        try (ServerSocket ss = new ServerSocket(port)) {
            System.out.println("Server läuft auf Port " + port);
            while (true) {
                Socket s = ss.accept();
                System.out.println("Neuer Spieler verbunden");
                ClientHandler handler = new ClientHandler(s, this);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean join(ClientHandler c) {
        if (started) {
            return false;
        }
        if (lobby.size() >= MAX_PLAYERS) {
            return false;
        }
        lobby.add(c);
        System.out.println(c.Name + " ist in der Lobby (" + lobby.size() + " Spieler)");

        if (starter != null) {
            starter = null;
            broadcast("Neuer Spieler da, bitte nochmal 'bereit' tippen");
        }
        return true;
    }

    public synchronized void leave(ClientHandler c) {
        lobby.remove(c);
        if (c == starter) {
            starter = null;
            if (!started) {
                broadcast("Der ausgeloste Spieler ist weg, bitte nochmal 'bereit' tippen");
            }
        }
        if (lobby.size() == 0) {
            started = false;
        }
    }

    public synchronized void chooseStarter() {
        if (started) {
            return;
        }
        if (lobby.size() < MIN_PLAYERS) {
            broadcast("Zu wenige Spieler, mindestens " + MIN_PLAYERS + " nötig");
            return;
        }
        int index = random.nextInt(lobby.size());
        starter = lobby.get(index);
        broadcast(starter.Name + " wurde ausgelost und darf das Spiel starten");
        starter.send("Du bist dran! Tippe 'start'");
    }

    public synchronized void startGame(ClientHandler c) {
        if (started) {
            return;
        }
        if (starter == null) {
            c.send("Zuerst 'bereit' tippen, damit ausgelost wird");
            return;
        }
        if (c != starter) {
            c.send("Du bist nicht dran, " + starter.Name + " darf starten");
            return;
        }
        started = true;
        broadcast("Das Spiel startet! " + starter.Name + " würfelt den Buchstaben");
    }

    public synchronized void broadcast(String msg) {
        for (ClientHandler c : lobby) {
            c.send(msg);
        }
    }
}
package Server.Board;

import Server.Board.*;

import Server.Board.BoardManager;
import Server.Board.Colour;
import Server.Board.Moves.Move;
import Server.Board.Pieces.Piece;
import Server.Board.Vector;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {

    private static final int DEFAULT_PORT = 8080;

    private final BoardManager manager = new BoardManager();

    private ClientHandler whiteClient = null;
    private ClientHandler blackClient = null;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;

        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        try {
            Server server = new Server();
            server.start(port);
        } catch (IOException exc) {
            System.out.println("Server error: " + exc.getMessage());
        }
    }

    public void start(int port) throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Chess server started on port " + port);

        while (true) {
            Socket socket = serverSocket.accept();

            synchronized (this) {
                if (whiteClient == null) {
                    whiteClient = new ClientHandler(socket, Colour.WHITE, this);
                    whiteClient.sendColour();
                    whiteClient.sendNewBoard();
                    new Thread(whiteClient).start();
                    System.out.println("White connected");
                }
                else if (blackClient == null) {
                    blackClient = new ClientHandler(socket, Colour.BLACK, this);
                    blackClient.sendColour();
                    blackClient.sendNewBoard();
                    new Thread(blackClient).start();
                    System.out.println("Black connected");
                }
                else {
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println("SERVER_FULL");
                    socket.close();
                }
            }
        }
    }

    public synchronized void handleRequestHighlight(ClientHandler client, Vector position) {
        System.out.println("SERVER highlight request: " + position.x + "," + position.y);
        System.out.println("SERVER whose turn: " + manager.getWhoseTurn());

        Piece selected = manager.getPieceAt(position);

        if (selected == null) {
            System.out.println("SERVER piece at position: null");
        }
        else {
            System.out.println(
                    "SERVER piece at position: " +
                            selected.getColour() + " " + selected.getType()
            );
        }

        ArrayList<Move> moves = manager.possibleMoves(position);

        if (moves == null) {
            System.out.println("SERVER possibleMoves returned null");
        }
        else {
            System.out.println("SERVER possibleMoves count: " + moves.size());
        }

        client.writer.println("RELAY_POSSIBLE_MOVES");

        if (moves != null) {
            for (Move move : moves) {
                System.out.println(
                        "SERVER sending move: " +
                                move.destinationPosition.x + "," + move.destinationPosition.y
                );

                client.writer.println(move.destinationPosition.x);
                client.writer.println(move.destinationPosition.y);
            }
        }

        client.writer.println("STOP");
    }

    public synchronized void handleMove(ClientHandler client, Vector start, Vector end) {
        ArrayList<Move> moves = manager.possibleMoves(start);

        if (moves == null) {
            return;
        }

        Move chosenMove = null;

        for (Move move : moves) {
            if (move.destinationPosition.x == end.x && move.destinationPosition.y == end.y) {
                chosenMove = move;
                break;
            }
        }

        if (chosenMove == null) {
            return;
        }

        manager.makeMove(chosenMove);

        broadcastNewBoard();
    }

    private void broadcastNewBoard() {
        if (whiteClient != null) {
            whiteClient.sendNewBoard();
        }

        if (blackClient != null) {
            blackClient.sendNewBoard();
        }
    }

    private synchronized void removeClient(ClientHandler client) {
        if (client == whiteClient) {
            whiteClient = null;
            System.out.println("White disconnected");
        }

        if (client == blackClient) {
            blackClient = null;
            System.out.println("Black disconnected");
        }
    }

    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private final Colour team;
        private final Server server;

        private final BufferedReader reader;
        private final PrintWriter writer;

        private ClientHandler(Socket socket, Colour team, Server server) throws IOException {
            this.socket = socket;
            this.team = team;
            this.server = server;

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        }
        private void sendColour() {
            writer.println("ASSIGN_COLOUR");
            writer.println(team.name());
        }
        @Override
        public void run() {
            try {
                while (true) {
                    String header = reader.readLine();

                    if (header == null) {
                        break;
                    }

                    if (header.equalsIgnoreCase("REQUEST_POSSIBLE_MOVES")) {
                        Vector position = readVector();
                        server.handleRequestHighlight(this, position);
                    }
                    else if (header.equalsIgnoreCase("MOVE")) {
                        Vector start = readVector();
                        Vector end = readVector();
                        server.handleMove(this, start, end);
                    }
                }
            }
            catch (IOException exc) {
                System.out.println(team + " connection lost");
            }
            finally {
                close();
                server.removeClient(this);
            }
        }

        private Vector readVector() throws IOException {
            int x = Integer.parseInt(reader.readLine());
            int y = Integer.parseInt(reader.readLine());
            return new Vector(x, y);
        }

        private void sendNewBoard() {
            writer.println("RELAY_NEW_BOARD");
            writer.println(server.manager.getWhoseTurn().name());

            for (int y = 0; y < 8; ++y) {
                for (int x = 0; x < 8; ++x) {
                    Vector position = new Vector(x, y);
                    Piece piece = server.manager.getPieceAt(position);

                    writer.println(x);
                    writer.println(y);

                    if (piece == null) {
                        writer.println("NONE");
                        writer.println("NONE");
                    }
                    else {
                        writer.println(piece.getType().name());
                        writer.println(piece.getColour().name());
                    }
                }
            }

            writer.println("STOP");
        }

        private void close() {
            try {
                socket.close();
            }
            catch (IOException ignored) {
            }
        }
    }
}
package Server.Serv;

import Server.Board.*;
import Server.Board.Moves.Move;
import Server.Board.Pieces.Piece;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server implements Runnable {
    private static final int PORT = 8080;

    private ServerSocket socket;
    private BoardManager manag;

    private ClientConnection whiteClient;
    private ClientConnection blackClient;

    private boolean running = true;
    private boolean gameOver = false;

    public Server() throws IOException {
        socket = new ServerSocket(PORT);
        manag = new BoardManager();
    }

    public static void main(String[] args) {
        try {
            Server server = new Server();
            new Thread(server).start();
        } catch (IOException e) {
            System.out.println("Could not start server: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        System.out.println("Chess server running on port " + PORT);

        while (running) {
            try {
                Socket clientSocket = socket.accept();
                addClient(clientSocket);
            } catch (IOException e) {
                if (running) {
                    System.out.println("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    private synchronized void addClient(Socket clientSocket) throws IOException {
        if (whiteClient == null) {
            whiteClient = new ClientConnection(clientSocket, this, Colour.WHITE);
            whiteClient.sendColour();
            whiteClient.sendNewBoard(manag);

            new Thread(whiteClient).start();

            System.out.println("White client connected");
        } else if (blackClient == null) {
            blackClient = new ClientConnection(clientSocket, this, Colour.BLACK);
            blackClient.sendColour();
            blackClient.sendNewBoard(manag);

            new Thread(blackClient).start();

            System.out.println("Black client connected");
        } else {
            PrintWriter tempOut = new PrintWriter(clientSocket.getOutputStream(), true);
            tempOut.println("SERVER_FULL");
            clientSocket.close();

            System.out.println("Rejected client because server is full");
        }
    }

    public synchronized void handleRequestPossibleMoves(ClientConnection client, Vector position) {
        if (gameOver) {
            client.sendPossibleMoves(null);
            return;
        }

        if (client.getTeam() != manag.getWhoseTurn()) {
            client.sendPossibleMoves(null);
            return;
        }

        Piece selectedPiece = manag.getPieceAt(position);

        if (selectedPiece == null || selectedPiece.getColour() != client.getTeam()) {
            client.sendPossibleMoves(null);
            return;
        }

        ArrayList<Move> moves = manag.possibleMoves(position);
        client.sendPossibleMoves(moves);
    }

    public synchronized void handleMove(ClientConnection client, Vector start, Vector end) {
        if (gameOver) {
            client.sendInvalidMove();
            return;
        }

        if (client.getTeam() != manag.getWhoseTurn()) {
            client.sendInvalidMove();
            return;
        }

        ArrayList<Move> moves = manag.possibleMoves(start);

        if (moves == null) {
            client.sendInvalidMove();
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
            client.sendInvalidMove();
            return;
        }

        manag.makeMove(chosenMove);

        broadcastNewBoard();

        System.out.println("After move:");
        System.out.println("Turn: " + manag.getWhoseTurn());
        System.out.println("Checkmate: " + manag.isCheckmate());
        System.out.println("Draw: " + manag.isDraw());

        if (manag.isCheckmate()) {
            System.out.println("SERVER: checkmate detected");
            gameOver = true;
            broadcastGameOver("CHECKMATE", manag.getWinner());
        } else if (manag.isDraw()) {
            System.out.println("SERVER: draw detected");
            gameOver = true;
            broadcastGameOver("DRAW", Colour.NONE);
            broadcastGameOver("DRAW", Colour.NONE);
        }
    }

    private synchronized void broadcastNewBoard() {
        if (whiteClient != null) {
            whiteClient.sendNewBoard(manag);
        }

        if (blackClient != null) {
            blackClient.sendNewBoard(manag);
        }
    }
    private synchronized void broadcastGameOver(String reason, Colour winner) {
        if (whiteClient != null) {
            whiteClient.sendGameOver(reason, winner);
        }

        if (blackClient != null) {
            blackClient.sendGameOver(reason, winner);
        }
    }

    public synchronized void removeClient(ClientConnection client) {
        if (client == whiteClient) {
            whiteClient = null;
            System.out.println("White client disconnected");
        }

        if (client == blackClient) {
            blackClient = null;
            System.out.println("Black client disconnected");
        }
    }

    public void stopServer() {
        running = false;

        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}
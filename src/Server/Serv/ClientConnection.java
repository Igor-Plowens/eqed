package Server.Serv;

import Server.Board.*;
import Server.Board.Moves.Move;
import Server.Board.Pieces.Piece;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClientConnection implements Runnable {
    private BufferedReader in;
    private PrintWriter out;

    private Socket connection;
    private Server server;
    private Colour team;

    public ClientConnection(Socket sock, Server server, Colour team) throws IOException {
        this.connection = sock;
        this.server = server;
        this.team = team;

        in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        out = new PrintWriter(connection.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            String command;

            while ((command = in.readLine()) != null) {
                if (command.equalsIgnoreCase("REQUEST_POSSIBLE_MOVES")) {
                    Vector position = readVector();
                    server.handleRequestPossibleMoves(this, position);
                } else if (command.equalsIgnoreCase("MOVE")) {
                    Vector start = readVector();
                    Vector end = readVector();

                    server.handleMove(this, start, end);
                } else if (command.equalsIgnoreCase("QUIT")) {
                    break;
                } else {
                    out.println("UNKNOWN_COMMAND");
                }
            }
        } catch (IOException e) {
            System.out.println(team + " client connection lost");
        } catch (NumberFormatException e) {
            System.out.println(team + " client sent invalid number data");
        } finally {
            close();
            server.removeClient(this);
        }
    }

    private Vector readVector() throws IOException {
        int x = Integer.parseInt(in.readLine());
        int y = Integer.parseInt(in.readLine());

        return new Vector(x, y);
    }

    public void sendColour() {
        out.println("ASSIGN_COLOUR");
        out.println(team.name());
    }

    public void sendPossibleMoves(ArrayList<Move> moves) {
        out.println("RELAY_POSSIBLE_MOVES");

        if (moves != null) {
            for (Move move : moves) {
                out.println(move.destinationPosition.x);
                out.println(move.destinationPosition.y);
            }
        }

        out.println("STOP");
    }

    public void sendNewBoard(BoardManager manag) {
        out.println("RELAY_NEW_BOARD");
        out.println(manag.getWhoseTurn().name());

        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 8; ++x) {
                Vector position = new Vector(x, y);
                Piece piece = manag.getPieceAt(position);

                out.println(x);
                out.println(y);

                if (piece == null) {
                    out.println("NONE");
                    out.println("NONE");
                } else {
                    out.println(piece.getType().name());
                    out.println(piece.getColour().name());
                }
            }
        }

        out.println("STOP");
    }

    public void sendInvalidMove() {
        out.println("INVALID_MOVE");
    }

    public void sendGameOver(String reason, Colour winner) {
        out.println("GAME_OVER");
        out.println(reason);
        out.println(winner.name());
    }

    public Colour getTeam() {
        return team;
    }

    private void close() {
        try {
            connection.close();
        } catch (IOException ignored) {
        }
    }
}
package Communication;

import Client.Chessboard.BoardView;
import Communication.IncomingMessage.RelayHighlight;
import Communication.IncomingMessage.RelayNewBoard;
import Communication.OutgoingMessage.MakeMove;
import Communication.OutgoingMessage.RequestHighlight;
import Client.Piece.Colour;
import Client.Piece.Piece;
import Client.Piece.PieceType;
import Client.Vector;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

import Communication.IncomingMessage.RelayGameOver;

public class ConnectionManager implements Runnable{
    final private Socket socket;
    final private BufferedReader reader;
    final private PrintWriter writer;
    private BoardView board;

    public ConnectionManager(Socket sock, BoardView board) throws IOException {
        this.board = board;
        socket = sock;
        reader = new BufferedReader( new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run(){
        while (true){
            try{
                String line = reader.readLine();
                if (line.equalsIgnoreCase("ASSIGN_COLOUR")) {
                    Colour colour = parseAssignedColour();

                    Platform.runLater(() -> {
                        board.setMyTeam(colour);
                    });
                }
                else if (line.equalsIgnoreCase("RELAY_POSSIBLE_MOVES")){
                    RelayHighlight res = parseRelayHighlight();
                    Platform.runLater(()->{
                        board.setHighlighted(res.possibleMoves);
                    });
                }
                else if (line.equalsIgnoreCase("RELAY_NEW_BOARD")) {
                    Colour whoseTurn = parseColour(reader.readLine());
                    RelayNewBoard res = parseRelayNewBoard();

                    Platform.runLater(() -> {
                        board.changeBoard(res.coordinates, res.pieces);
                        board.setWhoseTurn(whoseTurn);
                    });
                }
                else if (line.equalsIgnoreCase("GAME_OVER")) {
                    RelayGameOver res = parseGameOver();

                    Platform.runLater(() -> {
                        board.showGameOver(res.reason, res.winner);
                    });
                }
                else {
                    System.out.println("Unknown server message: " + line);
                }

            }
            catch (IOException exc){
                return;
            }
        }
    }



    public void sendRequestForHighlight(RequestHighlight request){


        writer.println(request.header());
        writer.println(request.position().x);
        writer.println(request.position().y);
    }

    public void sendMakeMove(MakeMove decision){
        writer.println(decision.header());
        writer.println(decision.positionStart().x);
        writer.println(decision.positionStart().y);
        writer.println(decision.positionEnd().x);
        writer.println(decision.positionEnd().y);
    }

    private RelayHighlight parseRelayHighlight() throws IOException{
        ArrayList<Vector> res = new ArrayList<>();
        String str = reader.readLine();
        while (!str.equalsIgnoreCase("STOP")){
            int x = Integer.parseInt(str);
            str = reader.readLine();
            int y = Integer.parseInt(str);
            res.add(new Vector(x, y));
            str = reader.readLine();
        }
        return new RelayHighlight(res);
    }

    private RelayNewBoard parseRelayNewBoard() throws IOException{
        ArrayList<Vector> coords = new ArrayList<>();
        ArrayList<Piece> pieces = new ArrayList<>();
        String str = reader.readLine();
        while (!str.equalsIgnoreCase("STOP")){
            int x = Integer.parseInt(str);
            str = reader.readLine();
            int y = Integer.parseInt(str);
            coords.add(new Vector(x, y));
            str = reader.readLine();
            PieceType type;
            switch (str){
                case "PAWN":{
                    type = PieceType.PAWN;
                    break;
                }
                case "ROOK":{
                    type = PieceType.ROOK;
                    break;
                }
                case "KNIGHT":{
                    type = PieceType.KNIGHT;
                    break;
                }
                case "BISHOP":{
                    type = PieceType.BISHOP;
                    break;
                }
                case "KING":{
                    type = PieceType.KING;
                    break;
                }
                case "QUEEN":{
                    type = PieceType.QUEEN;
                    break;
                }
                default:{
                    str =reader.readLine();
                    str = reader.readLine();
                    pieces.add(null); //empty spot
                    continue;
                }
            }
            str = reader.readLine();
            Colour col;
            if (str.equalsIgnoreCase("WHITE")){
                col = Colour.WHITE;
            }
            else{
                col = Colour.BLACK;
            }

            pieces.add(new Piece(col, type));
            str = reader.readLine();
        }
        return new RelayNewBoard(coords, pieces);
    }

    private RelayGameOver parseGameOver() throws IOException {
        String reason = reader.readLine();
        String winner = reader.readLine();

        return new RelayGameOver(reason, winner);
    }


    private Colour parseAssignedColour() throws IOException {
        return parseColour(reader.readLine());
    }

    private Colour parseColour(String str) {
        if (str.equalsIgnoreCase("WHITE")) {
            return Colour.WHITE;
        }

        return Colour.BLACK;
    }
}

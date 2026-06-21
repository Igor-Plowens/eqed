package Client.Communication.IncomingMessage;

import Client.Chessboard.BoardView;
import Client.Piece.Piece;
import Client.Vector;

import java.util.ArrayList;

public class RelayNewBoard {

    public final ArrayList<Vector> coordinates;
    public final ArrayList<Piece> pieces;
    public RelayNewBoard(ArrayList<Vector> coordinates, ArrayList<Piece> pieces){
        this.coordinates = coordinates;
        this.pieces = pieces;
    }



}






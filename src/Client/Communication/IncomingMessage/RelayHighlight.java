package Client.Communication.IncomingMessage;

import Client.Chessboard.BoardView;
import Client.Vector;

import java.util.ArrayList;

public class RelayHighlight {

    public final ArrayList<Vector> possibleMoves;

    public RelayHighlight(ArrayList<Vector> possibleMoves){
        this.possibleMoves = possibleMoves;
    }



}

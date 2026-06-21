package Server.Board.Moves;

import Server.Board.BoardState;
import Server.Board.Vector;

public class CastleMove extends Move {
    public CastleMove(Vector startingPosition, Vector destinationPosition){
        super(startingPosition, destinationPosition);
    }

    @Override
    public void makeMove(BoardState board){
        super.makeMove(board);
        Vector initialRookPosition;
        Vector finalRookPosition;
        if (destinationPosition.x == 6){
            initialRookPosition = new Vector(7, destinationPosition.y);
            finalRookPosition = new Vector(5, destinationPosition.y);
        }
        else{
            initialRookPosition = new Vector(0, destinationPosition.y);
            finalRookPosition = new Vector(3, destinationPosition.y);
        }

        Move mv = new Move(initialRookPosition, finalRookPosition) {
        };
        mv.makeMove(board);
    }
}



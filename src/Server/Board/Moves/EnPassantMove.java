package Server.Board.Moves;

import Server.Board.BoardState;
import Server.Board.Vector;

public class EnPassantMove extends Move{
    public EnPassantMove(Vector startingPosition, Vector destinationPosition){
        super(startingPosition, destinationPosition);
    }

    @Override
    public void makeMove(BoardState board){
        Vector takenPawnPosition = new Vector(destinationPosition.x, startingPosition.y);
        board.setPieceByCoords(takenPawnPosition, null);
        super.makeMove(board);
    }
}

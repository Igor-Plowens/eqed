package Server.Board.Moves;
import Server.Board.BoardState;
import Server.Board.Pieces.*;
import Server.Board.Vector;

public class Move {
    public Vector startingPosition;
    public Vector destinationPosition;
    public Move(Vector startingPosition, Vector destinationPosition /*, MoveType type */){
        this.startingPosition = startingPosition;
        this.destinationPosition = destinationPosition;
        //this.type = type;
    }


    public void makeMove(BoardState board){
        Piece piece = board.getPieceByCoords(startingPosition);
        piece.setHasMoved();
        board.setPieceByCoords(startingPosition, null);
        board.setPieceByCoords(destinationPosition, piece);

        if (piece.getType() == PieceType.PAWN && Math.abs(destinationPosition.y - startingPosition.y) == 2){
            ((Pawn) piece).setHasDoubleMoved();
        }
    }
}

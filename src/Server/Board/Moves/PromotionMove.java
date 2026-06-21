package Server.Board.Moves;

import Server.Board.BoardState;
import Server.Board.Pieces.Piece;
import Server.Board.Vector;

public class PromotionMove extends Move{
    Piece promotionPiece;
    public PromotionMove(Vector startingPosition, Vector destinationPosition, Piece promotionPiece){
        super(startingPosition, destinationPosition);
        this.promotionPiece = promotionPiece;
    }

    @Override
    public void makeMove(BoardState board){
        board.setPieceByCoords(destinationPosition, promotionPiece);
        board.setPieceByCoords(startingPosition, null);
    }
}

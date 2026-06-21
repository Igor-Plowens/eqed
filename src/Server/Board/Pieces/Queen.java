package Server.Board.Pieces;

import Server.Board.Colour;

import java.util.ArrayList;

public class Queen extends StrongPiece{
    public Queen(Colour col){
        super(PieceType.QUEEN, col);
        moveVectors = new ArrayList<>();
        giveDiagonalMoves();
        givePerpendicularMoves();
    }

    @Override
    public Piece copy(){
        return new Queen(colour);
    }
}

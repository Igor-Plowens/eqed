package Server.Board.Pieces;


import Server.Board.*;

import java.util.ArrayList;

public class Bishop extends StrongPiece {
    public Bishop(Colour col){
        super(PieceType.BISHOP, col);
        moveVectors = new ArrayList<>();
        giveDiagonalMoves();
    }

    @Override
    public Piece copy(){
        return new Bishop(colour);
    }
}

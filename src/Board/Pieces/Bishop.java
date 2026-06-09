package Board.Pieces;


import Board.*;

import java.util.ArrayList;

public class Bishop extends StrongPiece {
    public Bishop(Colour col, Vector vec){
        super(PieceType.BISHOP, col, vec);
        moveVectors = new ArrayList<>();
        giveDiagonalMoves();
    }
}

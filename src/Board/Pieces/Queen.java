package Board.Pieces;

import Board.Colour;
import Board.Vector;

import java.util.ArrayList;

public class Queen extends StrongPiece{
    public Queen(Colour col, Vector vec){
        super(PieceType.QUEEN, col, vec);
        moveVectors = new ArrayList<>();
        giveDiagonalMoves();
        givePerpendicularMoves();
    }
}

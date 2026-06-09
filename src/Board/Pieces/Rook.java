package Board.Pieces;

import Board.*;
import java.util.ArrayList;
import java.util.Iterator;

public class Rook extends StrongPiece{

    private boolean hasMoved = false;

    public Rook(Colour colour, Vector vec){
        super(PieceType.ROOK, colour, vec);
        givePerpendicularMoves();
    }

    public boolean hasMoved(){
        return hasMoved;
    }

    public void setHasMoved(){
        hasMoved = true;
    }

}

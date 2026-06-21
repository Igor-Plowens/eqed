package Server.Board.Pieces;

import Server.Board.*;
import java.util.ArrayList;

public class Rook extends StrongPiece{

    private boolean hasMoved = false;

    public Rook(Colour colour){
        super(PieceType.ROOK, colour);
        moveVectors = new ArrayList<>();
        givePerpendicularMoves();
    }

    public boolean hasMoved(){
        return hasMoved;
    }

    @Override
    public void setHasMoved(){
        hasMoved = true;
    }

    @Override
    public Piece copy(){
        Rook rk = new Rook(colour);
        rk.hasMoved = hasMoved;
        return rk;
    }
}

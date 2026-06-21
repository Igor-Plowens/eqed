package Server.Board.Pieces;

import Server.Board.Colour;
import Server.Board.Vector;

import java.util.ArrayList;

public class Knight extends WeakPiece{
    public Knight(Colour colour){
        super(PieceType.KNIGHT, colour);
        moveVectors = new ArrayList<>();
        int [] vecs = {-2, -1, 1, 2};
        for (int i = 0; i < vecs.length; ++i){
            for (int j = 0; j < vecs.length; ++j){
                if (Math.abs(vecs[i]) == Math.abs(vecs[j])) continue;
                moveVectors.add(new Vector(vecs[i], vecs[j]));
            }
        }
    }

    @Override
    public Piece copy(){
        return new Knight(colour);
    }
}

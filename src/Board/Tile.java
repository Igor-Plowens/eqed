package Board;

import Board.Pieces.Piece;

public class Tile {
    public Vector position;
    public Piece piece = null;

    public boolean hasPiece(){
        return !(piece == null);
    }

}

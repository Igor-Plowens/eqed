package Server.Board.Pieces;

import Server.Board.*;
import Server.Board.Moves.Move;

import java.util.ArrayList;

public abstract class Piece {
    protected PieceType pieceType;
    protected Colour colour;
    protected ArrayList<Vector> moveVectors;

    protected Piece(PieceType pieceType, Colour colour){
        this.pieceType = pieceType;
        this.colour = colour;
    }

    public abstract ArrayList<Move> potentialMoves(BoardState state, Vector position);
    public abstract ArrayList<Vector> attackedSquares(BoardState state, Vector position);

    public abstract Piece copy();


    public PieceType getType(){
        return pieceType;
    }
    public Colour getColour(){
        return colour;
    }

    public void setHasMoved(){}


}


package Board.Pieces;

import Board.*;

import java.util.ArrayList;

public abstract class Piece {
    protected PieceType pieceType;
    protected Colour colour;
    protected Vector position;
    protected ArrayList<Vector> moveVectors;

    protected Piece(PieceType pieceType, Colour colour, Vector position){
        this.pieceType = pieceType;
        this.colour = colour;
        this.position = position;
    }

    public ArrayList<Move> getMoves(BoardState state){
        return potentialMoves(state);
    }
    protected abstract ArrayList<Move> potentialMoves(BoardState state);

    public PieceType getType(){
        return pieceType;
    }
    public Colour getColour(){
        return colour;
    }

    public Vector getPosition(){
        return position;
    }

    public void setPosition(Vector vec){
        position = vec;
    }
}

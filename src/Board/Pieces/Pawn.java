package Board.Pieces;
import Board.*;

import java.util.ArrayList;
import java.util.Iterator;

public class Pawn extends WeakPiece{

    private boolean hasMoved = false;
    private boolean justDoubleMoved = false;

    public Pawn(Colour colour, Vector position){
        super(PieceType.PAWN, colour, position);
    }



    @Override
    protected ArrayList<Move> potentialMoves(BoardState board){
        ArrayList<Move> moves = super.potentialMoves(board);
        int directionSign = (colour == Colour.WHITE ? -1 : 1);
        for (Move move: moves){
            if (Vector.compareVectors(move.destinationTile.position, Vector.addVectors(position, new Vector(0, directionSign)))){
                move.type = MoveType.REGULAR;
                continue;
            }
            if (Vector.compareVectors(move.destinationTile.position, Vector.addVectors(position, new Vector(0, directionSign * 2)))){
                move.type = MoveType.DOUBLE;
                continue;
            }
            move.type = MoveType.TAKING;
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getMoves(BoardState board){
        ArrayList<Move> potentialMoves = potentialMoves(board);
        Iterator<Move> it = potentialMoves.iterator();
        int directionSign = (colour == Colour.WHITE ? -1 : 1);
        int lastRank = (colour == Colour.WHITE ? 0 : 7);
        while (it.hasNext()){
            Move move = it.next();
            if (move.type == MoveType.REGULAR && move.destinationTile.hasPiece()){
                it.remove();
            }
            else if (move.type == MoveType.DOUBLE &&
                    (move.destinationTile.hasPiece() || board.getTileByCoords(Vector.addVectors(position, new Vector(0, directionSign))).hasPiece() || hasMoved)){
                it.remove();
            }
            else if (move.type == MoveType.TAKING){
                if (move.destinationTile.hasPiece() && move.destinationTile.piece.colour != colour) { // taking
                    if (move.destinationTile.position.y == lastRank) move.type = MoveType.TAKING_PROMOTION;
                    else move.type = MoveType.REGULAR_PROMOTION;
                    continue;
                }
                Vector delta = ( move.destinationTile.position.x > position.x ? new Vector(1, 0) : new Vector(-1, 0) );
                Vector pos = Vector.addVectors(position, delta);
                if (    board.getTileByCoords(pos).hasPiece() &&
                        board.getTileByCoords(pos).piece.pieceType == PieceType.PAWN &&
                        board.getTileByCoords(pos).piece.colour != colour &&
                        ((Pawn) board.getTileByCoords(pos).piece).justDoubleMoved
                    ){
                    move.type = (delta.x == 1 ? MoveType.EN_PASSANT_RIGHT : MoveType.EN_PASSANT_LEFT);
                    continue;
                }
            }
            if (move.destinationTile.position.y == lastRank) move.type = MoveType.REGULAR_PROMOTION;
        }
        return potentialMoves;
    }
}

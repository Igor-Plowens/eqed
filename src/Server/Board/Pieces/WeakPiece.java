package Server.Board.Pieces;

import Server.Board.*;
import Server.Board.Moves.Move;

import java.util.ArrayList;

public abstract class WeakPiece extends Piece{
    public WeakPiece(PieceType type, Colour colour){
        super(type, colour);
    }

    @Override
    public ArrayList<Move> potentialMoves(BoardState board, Vector position){
        ArrayList<Move> res = new ArrayList<>();
        for (Vector moveVec : moveVectors) {
            Vector testedPosition = position.copy();
            testedPosition.addVector(moveVec);
            if (!board.verifyCoordinates(testedPosition)) continue;
            Piece analyzedPiece = board.getPieceByCoords(testedPosition);

            if (analyzedPiece != null && analyzedPiece.colour == colour) continue;
            res.add(new Move(position.copy(), testedPosition.copy()));
        }
        return res;
    }
    @Override
    public ArrayList<Vector> attackedSquares(BoardState state, Vector postion){
        ArrayList<Move> temp = potentialMoves(state, postion);
        ArrayList<Vector> res = new ArrayList<>();

        for (Move move: temp){
            res.add(move.destinationPosition);
        }
        return res;
    }
}

package Server.Board.Pieces;

import Server.Board.*;
import Server.Board.Moves.Move;

import java.util.ArrayList;

public abstract class StrongPiece extends Piece {

    protected StrongPiece(PieceType type, Colour colour){
        super(type, colour);
    }


    protected void giveDiagonalMoves(){
        moveVectors.add(new Vector(1, 1));
        moveVectors.add(new Vector(1, -1));
        moveVectors.add(new Vector(-1, 1));
        moveVectors.add(new Vector(-1, -1));
    }

    protected void givePerpendicularMoves(){
        moveVectors.add(new Vector(1, 0));
        moveVectors.add(new Vector(0, -1));
        moveVectors.add(new Vector(-1, 0));
        moveVectors.add(new Vector(0, 1));
    }

    @Override
    public ArrayList<Move> potentialMoves(BoardState board, Vector position){
        ArrayList<Move> res = new ArrayList<>();
        for (Vector moveVec : moveVectors) {
            Vector testedPosition = position.copy(); //todo: factory/copy function
            testedPosition.addVector(moveVec);
            while (board.verifyCoordinates(testedPosition)) {
                if (!board.verifyCoordinates(testedPosition)) break;
                Piece analyzedPiece = board.getPieceByCoords(testedPosition);
                if (analyzedPiece == null) { //puste pole
                    res.add(new Move(position.copy(), testedPosition.copy()));
                } else if (analyzedPiece.colour != colour) { //wroga figura
                    res.add(new Move(position.copy(), testedPosition.copy()));;
                    break;
                } else { //sprzymierzona figura
                    break;
                }
                testedPosition.addVector(moveVec);
            }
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

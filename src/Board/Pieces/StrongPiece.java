package Board.Pieces;

import Board.*;

import java.util.ArrayList;

public class StrongPiece extends Piece {

    protected StrongPiece(PieceType type, Colour colour, Vector position){
        super(type, colour, position);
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
    protected ArrayList<Move> potentialMoves(BoardState board){
        ArrayList<Move> res = new ArrayList<>();
        for (Vector moveVec : moveVectors) {
            Vector testedPosition = new Vector(position.x, position.y); //todo: factory/copy function
            testedPosition.addVector(moveVec);
            while (board.verifyCoordinates(testedPosition)) {
                if (!board.verifyCoordinates(testedPosition)) break;
                Tile analyzedTile = board.getTileByCoords(testedPosition);
                if (!analyzedTile.hasPiece()) { //puste pole
                    res.add(new Move(board.getTileByCoords(position), analyzedTile, MoveType.REGULAR));
                } else if (analyzedTile.piece.colour != colour) { //wroga figura
                    res.add(new Move(board.getTileByCoords(position), analyzedTile, MoveType.TAKING));
                    break;
                } else { //sprzymierzona figura
                    break;
                }
                testedPosition.addVector(moveVec);
            }
        }
        return res;
    }
}

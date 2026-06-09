package Board.Pieces;

import Board.*;

import java.util.ArrayList;

public abstract class WeakPiece extends Piece{
    public WeakPiece(PieceType type, Colour colour, Vector position){
        super(type, colour, position);
        moveVectors = new ArrayList<>();

        if (type == PieceType.KNIGHT){
            //generacja wszystkich mozliwych kombinacji
            int [] vecs = {-2, -1, 1, 2};
            for (int i = 0; i < vecs.length; ++i){
                for (int j = 0; j < vecs.length; ++j){
                    if (Math.abs(vecs[i]) == Math.abs(vecs[j])) continue;
                    moveVectors.add(new Vector(vecs[i], vecs[j]));
                }
            }
        }

        if (type == PieceType.KING){
            for (int i = -1; i <=1; ++i){
                for (int j = -1; j <= 1; ++j){
                    moveVectors.add(new Vector(i, j));
                }
            }
            moveVectors.add(new Vector(-2, 0));
            moveVectors.add(new Vector(2, 0));
        }

        if (type == PieceType.PAWN){
            int directionSign = (colour == Colour.WHITE ? -1 : 1);
            moveVectors.add(new Vector(0, directionSign)); //normal move
            moveVectors.add(new Vector(0, directionSign * 2)); //double move
            moveVectors.add(new Vector(1, directionSign)); //take right
            moveVectors.add(new Vector(-1, directionSign)); //take left
        }
    }

    @Override
    protected ArrayList<Move> potentialMoves(BoardState board){
        ArrayList<Move> res = new ArrayList<>();
        for (Vector moveVec : moveVectors) {
            Vector testedPosition = new Vector(position.x, position.y); //todo: factory/copy function
            testedPosition.addVector(moveVec);
            if (!board.verifyCoordinates(testedPosition)) continue;
            Tile analyzedTile = board.getTileByCoords(testedPosition);

            if (analyzedTile.hasPiece()){
                if (analyzedTile.piece.colour == colour) continue; //sprzymierzona
                res.add(new Move(board.getTileByCoords(position), analyzedTile, MoveType.TAKING)); //wroga
            }

            if (analyzedTile.piece.colour == colour) { //puste pole
                res.add(new Move(board.getTileByCoords(position), analyzedTile, MoveType.REGULAR));
            }
        }
        return res;
    }
}

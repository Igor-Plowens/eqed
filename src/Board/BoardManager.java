package Board;

import Board.Pieces.*;

import java.util.ArrayList;

public class BoardManager {
    BoardState state;

    public Colour whoIsChecked(){
        Vector pos = new Vector(0, 0);
        for (int i  =0; i < 8; ++i){
            pos.y = i;
            for (int j = 0; j < 8; j++){
                pos.x = j;

                if (!state.getTileByCoords(pos).hasPiece()) continue;
                ArrayList<Move> moves = state.getTileByCoords(pos).piece.getMoves(state);
                for (Move move: moves){
                    if ( (move.type == MoveType.TAKING || move.type == MoveType.TAKING_PROMOTION) && move.destinationTile.piece.getType() == PieceType.KING){
                        return move.destinationTile.piece.getColour();
                    }
                }
            }
        }
        return Colour.NONE;
    }

    private void makeSimpleMove(Piece piece, Tile destinationTile){
        state.getTileByCoords(piece.getPosition()).piece = null;
        piece.setPosition(new Vector(destinationTile.position.x, destinationTile.position.y)); //todo; copy vectors
        destinationTile.piece = piece;

    }

    private void makeSimpleMove(Move move){
        move.startingTile.piece.setPosition(new Vector(move.destinationTile.position.x, move.destinationTile.position.y)); //todo; copy vectors
        move.destinationTile.piece = move.startingTile.piece;
        move.startingTile.piece = null;
    }

    private void makeShortCastle(King king, Rook rook){
        makeSimpleMove(king, state.getTileByCoords(new Vector(king.getPosition().x + 2, king.getPosition().y)));
        makeSimpleMove(rook, state.getTileByCoords(new Vector(king.getPosition().x - 1, king.getPosition().y)));
        king.setHasMoved();
        rook.setHasMoved();
    }

    private void makeLongCastle(King king, Rook rook){
        makeSimpleMove(king, state.getTileByCoords(new Vector(king.getPosition().x - 2, king.getPosition().y)));
        makeSimpleMove(rook, state.getTileByCoords(new Vector(king.getPosition().x + 1, king.getPosition().y)));
        king.setHasMoved();
        rook.setHasMoved();
    }

    private void





    private boolean checkCastling(Move move){
        Colour pieceColour = move.startingTile.piece.getColour();
        Piece piece = move.startingTile.piece;
        if (whoIsChecked() == pieceColour){ //king is checked right now
            return false;
        }

        int direction = (move.type == MoveType.SHORT_CASTLE ? 1 : -1);
        Vector pos = new Vector(move.startingTile.position.x + direction, move.startingTile.position.y); //todo: copy vectors helper function
        makeSimpleMove(piece, state.getTileByCoords(pos));
        if (whoIsChecked() == pieceColour){
            makeSimpleMove(piece, move.startingTile);
            return false;
        }

        pos.x += direction;
        makeSimpleMove(piece, state.getTileByCoords(pos));
        if (whoIsChecked() == pieceColour){
            makeSimpleMove(piece, move.startingTile);
            return false;
        }
        return true;
    }


    public boolean checkMove(Move move){
        if (move.type == MoveType.SHORT_CASTLE || move.type == MoveType.LONG_CASTLE){
            return checkCastling(move);
        }


    }

}

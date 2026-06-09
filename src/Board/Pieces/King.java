package Board.Pieces;

import Board.*;

import java.util.ArrayList;
import java.util.Iterator;

public class King extends WeakPiece {
    private boolean hasMoved = false;

    public King(Colour colour, Vector position){
        super(PieceType.KING, colour, position);
    }

    @Override
    protected ArrayList<Move> potentialMoves(BoardState board){
        ArrayList<Move> moves = super.potentialMoves(board);
        for (Move move: moves){
            if (Vector.compareVectors(move.destinationTile.position, Vector.addVectors(position, new Vector(2, 0)))){
                move.type = MoveType.SHORT_CASTLE;
                continue;
            }
            if (Vector.compareVectors(move.destinationTile.position, Vector.addVectors(position, new Vector(-2, 0)))){
                move.type = MoveType.LONG_CASTLE;
                continue;
            }
        }
        return moves;
    }

    @Override
    public ArrayList<Move> getMoves(BoardState board){
        ArrayList<Move> moves = potentialMoves(board);
        Iterator<Move> it = moves.iterator();
        while (it.hasNext()){
            Move move = it.next();
            if (move.type == MoveType.SHORT_CASTLE || move.type == MoveType.LONG_CASTLE){
                if (hasMoved){
                    it.remove();
                    continue;
                }
                int dir = (move.type == MoveType.SHORT_CASTLE ? 1 : -1);
                Vector test = new Vector(position.x, position.y);

                int numberOfChecks = (move.type == MoveType.SHORT_CASTLE ? 2: 3);

                boolean flag = false;
                for (int i = 0; i < numberOfChecks; ++i ){
                    test.x += dir;
                    if (board.getTileByCoords(test).hasPiece()){
                        it.remove();
                        flag = true;
                        break;
                    }
                }
                if (flag) continue;
                test.y = position.y;
                if (move.type == MoveType.SHORT_CASTLE){
                    test.x = 7;
                }
                else{
                    test.x = 0;
                }
                if (!board.getTileByCoords(test).hasPiece() || board.getTileByCoords(test).piece.getType() != PieceType.ROOK || board.getTileByCoords(test).piece.getColour() != colour || ((Rook) board.getTileByCoords(test).piece).hasMoved()){
                    it.remove();
                    continue;
                }
            }
        }
        return moves;
    }

    public void setHasMoved(){
        hasMoved = true;
    }
}

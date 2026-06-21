package Server.Board.Pieces;
import Server.Board.*;
import Server.Board.Moves.*;

import java.util.ArrayList;

public class Pawn extends WeakPiece{

    private boolean hasMoved = false;
    private boolean justDoubleMoved = false;

    public Pawn(Colour colour){
        super(PieceType.PAWN, colour);
    }



    @Override
    public ArrayList<Move> potentialMoves(BoardState board, Vector position){
        int directionSign = (colour == Colour.WHITE ? -1 : 1);
        int lastRank = (colour == Colour.WHITE ? 0 : 7);

        ArrayList<Move> moves = new ArrayList<>();

        Vector test = position.copy();
        test.y += directionSign;
        if (board.verifyCoordinates(test) && board.getPieceByCoords(test) == null) {
            if (test.y == lastRank) moves.add(new PromotionMove(position.copy(), test.copy(), new Queen(colour)));
            else moves.add(new Move(position.copy(), test.copy()));
        }
        test.x += 1;
        if (board.verifyCoordinates(test)){
            if (board.getPieceByCoords(test) != null && board.getPieceByCoords(test).colour != colour){
                if (test.y == lastRank){
                    moves.add(new PromotionMove(position.copy(), test.copy(), new Queen(colour)));
                }
                else{
                    moves.add(new Move(position.copy(), test.copy()));
                }
            }
            test.y -= directionSign;
            Piece tested = board.getPieceByCoords(test);
            if (tested != null && tested.colour != colour && tested.getType() == PieceType.PAWN && ((Pawn) tested).justDoubleMoved){
                moves.add(new EnPassantMove(position.copy(), new Vector(test.x, test.y + directionSign)));
            }
            test.y += directionSign;
        }

        test.x -= 2;
        if (board.verifyCoordinates(test)){
            if (board.getPieceByCoords(test) != null && board.getPieceByCoords(test).colour != colour){
                if (test.y == lastRank){
                    moves.add(new PromotionMove(position.copy(), test.copy(), new Queen(colour)));
                }
                else{
                    moves.add(new Move(position.copy(), test.copy()));
                }
            }
            test.y -= directionSign;
            Piece tested = board.getPieceByCoords(test);
            if (tested != null && tested.colour != colour && tested.getType() == PieceType.PAWN && ((Pawn) tested).justDoubleMoved){
                moves.add(new EnPassantMove(position.copy(), new Vector(test.x, test.y + directionSign)));
            }
            test.y += directionSign;
        }

        test.x += 1;

        test.y += directionSign;
        if (!hasMoved & board.verifyCoordinates(test) && board.getPieceByCoords(test) == null && board.getPieceByCoords(new Vector(test.x, test.y - directionSign)) == null) {
            moves.add(new Move(position.copy(), test.copy()));
        }
        return moves;
    }

    @Override
    public void setHasMoved(){
        hasMoved = true;
    }

    public void setHasDoubleMoved(){
        justDoubleMoved = true;
    }

    public void unsetHasDoubleMoved(){
        justDoubleMoved = false;
    }

    @Override
    public Piece copy(){
        Pawn pwn = new Pawn(colour);
        pwn.hasMoved = hasMoved;
        pwn.justDoubleMoved = justDoubleMoved;
        return pwn;
    }

}

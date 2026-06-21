package Server.Board.Pieces;

import Server.Board.*;
import Server.Board.Moves.CastleMove;
import Server.Board.Moves.Move;

import java.util.ArrayList;

public class King extends WeakPiece {
    private boolean hasMoved = false;

    public King(Colour colour){
        super(PieceType.KING, colour);
        moveVectors = new ArrayList<>();
        for (int i = -1; i <=1; ++i){
            for (int j = -1; j <= 1; ++j){
                moveVectors.add(new Vector(i, j));
            }
        }
        //moveVectors.add(new Vector(-2, 0));
        //moveVectors.add(new Vector(2, 0)); nie bedzie tu wektora roszady: odpowiedzialnosc override potential moves / get moves
    }

    @Override
    public ArrayList<Move> potentialMoves(BoardState board, Vector position){
        ArrayList<Move> moves = super.potentialMoves(board, position);
        if (hasMoved || board.isChecked(colour)) return moves;
        if (checkIfShortCastle(board, position)){
            Vector destinationPosition = position.copy();
            destinationPosition.x = 6;
            moves.add(new CastleMove(position.copy(), destinationPosition));
        }
        if (checkIfLongCastle(board, position)){
            Vector destinationPosition = position.copy();
            destinationPosition.x = 2;
            moves.add(new CastleMove(position.copy(), destinationPosition));
        }
        return moves;
    }

    @Override
    public ArrayList<Vector> attackedSquares(BoardState state, Vector position){
        ArrayList<Move> moves = super.potentialMoves(state, position);
        ArrayList<Vector> res = new ArrayList<>();
        for (Move move: moves){
            res.add(move.destinationPosition);
        }
        return res;
    }

    private boolean checkIfShortCastle(BoardState board, Vector position){
        Vector test = position.copy();
        for (int i =0; i < 2; ++i){
            test.x += 1;
            if (board.getPieceByCoords(test) != null) return false;
            board.setPieceByCoords(test, this);
            board.setPieceByCoords(position, null);
            boolean checkTest = board.isChecked(colour);
            board.setPieceByCoords(position, this);
            board.setPieceByCoords(test, null);
            if (checkTest) return false;
        }
        test.x = 7;
        Piece analyzedRook = board.getPieceByCoords(test);
        if (analyzedRook == null || analyzedRook.getType() != PieceType.ROOK || analyzedRook.getColour() != colour || ((Rook) analyzedRook).hasMoved()){
            return false;
        }
        return true;
    }

    private boolean checkIfLongCastle(BoardState board, Vector position){
        Vector test = position.copy();
        for (int i = 0; i < 3; ++i){
            test.x -= 1;
            if (board.getPieceByCoords(test) != null) return false;

            if (i == 2) break;

            board.setPieceByCoords(test, this);
            board.setPieceByCoords(position, null);
            boolean checkTest = board.isChecked(colour);
            board.setPieceByCoords(position, this);
            board.setPieceByCoords(test, null);
            if (checkTest) return false;
        }
        test.x = 0;
        Piece analyzedRook = board.getPieceByCoords(test);
        if (analyzedRook == null || analyzedRook.getType() != PieceType.ROOK || analyzedRook.getColour() != colour || ((Rook) analyzedRook).hasMoved()){
            return false;
        }
        return true;
    }


    @Override
    public void setHasMoved(){
        hasMoved = true;
    }

    @Override
    public Piece copy(){
        King kg = new King(colour);
        kg.hasMoved = hasMoved;
        return kg;
    }
}

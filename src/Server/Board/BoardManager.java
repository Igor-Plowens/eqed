package Server.Board;

import Server.Board.Moves.Move;
import Server.Board.Pieces.*;

import java.util.ArrayList;
import java.util.Iterator;

public class BoardManager {

    //todo: checkmate and stalemate checking
    BoardState state;
    BoardState testing;

    Colour whoseTurn;

    public BoardManager(){
        resetEverything();
    }

    private void resetDoubleMovedCache(Colour col){
        for (int i = 0; i < 8; ++i){
            for (int j = 0; j < 8; ++j){
                Piece analyzed = state.getPieceByCoords(new Vector(i, j));
                if (analyzed != null && analyzed.getType() == PieceType.PAWN && analyzed.getColour() == col){
                    ((Pawn) analyzed).unsetHasDoubleMoved();
                }
            }
        }
    }
    public void resetEverything(){
        state = new BoardState();
        testing = new BoardState();
        whoseTurn = Colour.WHITE;
    }


    public Colour getWhoseTurn(){
        return whoseTurn;
    }

    public ArrayList<Move> possibleMoves(Vector position){ //for highlighting
        return legalMovesFor(position, whoseTurn);
    }


    private ArrayList<Move> legalMovesFor(Vector position, Colour side){
        if (state.getPieceByCoords(position) == null) return null;

        if (state.getPieceByCoords(position).getColour() != side) return null;

        ArrayList<Move> testedMoves = state.getPieceByCoords(position).potentialMoves(state, position);

        Iterator<Move> it = testedMoves.iterator();

        while (it.hasNext()){
            Move move = it.next();

            testing.copy(state);
            move.makeMove(testing);

            if (testing.isChecked(side)){
                it.remove();
            }
        }

        return testedMoves;
    }

    public boolean hasAnyLegalMove(Colour side){
        for (int y = 0; y < 8; ++y){
            for (int x = 0; x < 8; ++x){
                Vector position = new Vector(x, y);
                Piece piece = state.getPieceByCoords(position);

                if (piece == null || piece.getColour() != side) continue;

                ArrayList<Move> moves = legalMovesFor(position, side);

                if (moves != null && !moves.isEmpty()){
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isCheckmate(){
        return state.isChecked(whoseTurn) && !hasAnyLegalMove(whoseTurn);
    }

    public boolean isStalemate(){
        return !state.isChecked(whoseTurn) && !hasAnyLegalMove(whoseTurn);
    }

    public boolean isDraw(){
        return isStalemate() || hasInsufficientMaterial();
    }

    public Colour getWinner(){
        return whoseTurn == Colour.WHITE ? Colour.BLACK : Colour.WHITE;
    }

    private boolean hasInsufficientMaterial(){
        int minorPieces = 0;

        for (int y = 0; y < 8; ++y){
            for (int x = 0; x < 8; ++x){
                Piece piece = state.getPieceByCoords(new Vector(x, y));

                if (piece == null) continue;

                switch (piece.getType()){
                    case KING:
                        break;

                    case BISHOP:
                    case KNIGHT:
                        minorPieces++;
                        break;

                    default:
                        return false;
                }
            }
        }

        return minorPieces <= 1;
    }


    public void makeMove(Move move){
        move.makeMove(state);
        whoseTurn = (whoseTurn == Colour.WHITE ? Colour.BLACK : Colour.WHITE);
        resetDoubleMovedCache(whoseTurn);
    }

    public void printBoard(){ //todo: remove
        state.print();
    }//deprecated

    public Piece getPieceAt(Vector position) {
        return state.getPieceByCoords(position);
    }
}

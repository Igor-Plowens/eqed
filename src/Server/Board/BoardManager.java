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
        if (state.getPieceByCoords(position) == null) return null;
        if (state.getPieceByCoords(position).getColour() != whoseTurn) return null;

        ArrayList<Move> testedMoves = state.getPieceByCoords(position).potentialMoves(state, position);
        Iterator<Move> it = testedMoves.iterator();
        while (it.hasNext()){
            Move move = it.next();
            testing.copy(state);
            move.makeMove(testing);
            if (testing.isChecked(whoseTurn)){
                it.remove();
            }
        }
        return testedMoves;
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

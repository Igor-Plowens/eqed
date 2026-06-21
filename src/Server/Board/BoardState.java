package Server.Board;

import Server.Board.Moves.Move;
import Server.Board.Pieces.*;

import java.util.ArrayList;

public class BoardState {
    private Piece[][] state = new Piece[8][8];

    public BoardState(){
        state[0][0] = new Rook(Colour.BLACK);
        state[0][1] = new Knight(Colour.BLACK);
        state[0][2] = new Bishop(Colour.BLACK);
        state[0][3] = new Queen(Colour.BLACK);
        state[0][4] = new King(Colour.BLACK);
        state[0][5] = new Bishop(Colour.BLACK);
        state[0][6] = new Knight(Colour.BLACK);
        state[0][7] = new Rook(Colour.BLACK);

        for (int i = 0; i < 8; ++i){
            state[1][i] = new Pawn(Colour.BLACK);
        }



        state[7][0] = new Rook(Colour.WHITE);
        state[7][1] = new Knight(Colour.WHITE);
        state[7][2] = new Bishop(Colour.WHITE);
        state[7][3] = new Queen(Colour.WHITE);
        state[7][4] = new King(Colour.WHITE);
        state[7][5] = new Bishop(Colour.WHITE);
        state[7][6] = new Knight(Colour.WHITE);
        state[7][7] = new Rook(Colour.WHITE);

        for (int i = 0; i < 8; ++i){
            state[6][i] = new Pawn(Colour.WHITE);
        }

    }

    public boolean verifyCoordinates(Vector coords){
        if (coords.x > 7 || coords.x < 0 || coords.y > 7 || coords.y < 0){
            return false;
        }
        return true;
    }
    public Piece getPieceByCoords(Vector coords){
        if (!verifyCoordinates(coords)){
            throw new RuntimeException("Invalid coordinates (getPieceByCoords)");
        }
        return state[coords.y][coords.x];
    }
    public void setPieceByCoords(Vector coords, Piece piece){
        if (!verifyCoordinates(coords)){
            throw new RuntimeException("Invalid coordinates (setPieceByCoords)");
        }
        state[coords.y][coords.x] = piece;
    }


    public boolean isChecked(Colour testedSide){
        for (int y = 0; y < 8; ++y){
            for (int x = 0; x < 8; ++x){
                Piece analyzedPiece = state[y][x];
                if (analyzedPiece == null || analyzedPiece.getColour() == testedSide) continue;

                ArrayList<Move> moves = analyzedPiece.potentialMoves(this, new Vector(x, y));
                for (Move move: moves){
                    Piece target = getPieceByCoords(move.destinationPosition);
                    if (target != null && target.getColour() == testedSide && target.getType() == PieceType.KING){
                        return true;
                    }
                }
            }
        }
        return false;
    }



    public void print(){ //todo: later remove
        for (int y = 0; y < 8; ++y){
            for (int x = 0; x < 8; ++x){
                Piece piece = state[y][x];
                if (piece == null){
                    System.out.print("_");
                    continue;
                }
                char letter;
                switch (piece.getType()){
                    case ROOK:{
                        letter = 'r';
                        break;
                    }
                    case KNIGHT:{
                        letter = 'h';
                        break;
                    }
                    case BISHOP:{
                        letter = 'b';
                        break;
                    }
                    case KING:{
                        letter = 'k';
                        break;
                    }
                    case QUEEN:{
                        letter = 'q';
                        break;
                    }
                    default:{
                        letter = 'p';
                        break;
                    }
                }
                if (piece.getColour() == Colour.WHITE){
                    letter = Character.toUpperCase(letter);
                }
                System.out.print(letter);
            }
            System.out.println();
        }
    }






    public void copy(BoardState arg){
        for (int i = 0; i < 8; ++i){
            for (int j = 0; j < 8; ++j){
                state[i][j] = arg.state[i][j] == null ? null: arg.state[i][j].copy();
            }
        }
    }
}

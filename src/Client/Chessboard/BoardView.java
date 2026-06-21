package Client.Chessboard;

import Communication.ConnectionManager;
import Communication.OutgoingMessage.MakeMove;
import Communication.OutgoingMessage.RequestHighlight;
import Client.Piece.Colour;
import Client.Piece.Piece;
import Client.Piece.PieceType;
import Client.Vector;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;

import javafx.scene.control.Alert;

public class BoardView {
    private boolean myTurn;
    private Colour myTeam;


    private TileView[][] tiles = new TileView[8][8];
    private TileView selectedTile = null;
    private ArrayList<TileView> higlightedTiles = new ArrayList<>();


    private final int TILE_WIDTH = 80;
    private final int TILE_HEIGHT = 80;

    private GridPane grid;

    private ConnectionManager connectionManager;

    public void setMyTeam(Colour myTeam) {
        this.myTeam = myTeam;
    }


    public BoardView() throws IOException {
        this.grid = new GridPane();
        setInitialConditions();
    }

    public void setHighlighted(ArrayList<Vector> coordinates){
        for (TileView tile : higlightedTiles){
            tile.unHighlight();
        }
        higlightedTiles.clear();
        for (Vector vec : coordinates){
            highlightTile(vec);
            higlightedTiles.add(tiles[vec.y][vec.x]);
        }
    }

    public void showGameOver(String reason, String winner) {
        myTurn = false;
        resetVisuals();

        String message;

        if (reason.equalsIgnoreCase("CHECKMATE")) {
            message = "Checkmate. " + winner + " wins.";
        } else {
            message = "Draw.";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game over");
        alert.setHeaderText(message);
        alert.show();
    }

    public void changeBoard(ArrayList<Vector> coordinates, ArrayList<Piece> pieces){
        for (int i = 0; i < coordinates.size(); ++i){
            setPiece(coordinates.get(i), pieces.get(i));
        }
    }

    public void setWhoseTurn(Colour whoseTurn) {
        myTurn = (myTeam != null && myTeam == whoseTurn);

        if (!myTurn) {
            resetVisuals();
        }
    }

    private void resetVisuals(){
        for (TileView tile : higlightedTiles){
            tile.unHighlight();
        }
        higlightedTiles.clear();
        if (selectedTile != null) {
            selectedTile.unHighlight();
            selectedTile = null;
        }
    }

    public void changeTurn(){
        myTurn = !myTurn;
        if (!myTurn){
            resetVisuals();
        }
    }



    public void selectTile(TileView tile){
        if (!myTurn) return; //out of turn
        if (tile == selectedTile) return; // nothing to do
        if (higlightedTiles.contains(tile)){
            MakeMove dec = new MakeMove("MOVE", selectedTile.position, tile.position);
            connectionManager.sendMakeMove(dec);
            resetVisuals();
            return;
        }
        if (tile.getPiece() == null || tile.getPiece().colour != myTeam){
            resetVisuals();
            return;
        }
        if (selectedTile != null) selectedTile.unHighlight();
        selectedTile = tile;
        selectedTile.highlightGreen();
        RequestHighlight high = new RequestHighlight("REQUEST_POSSIBLE_MOVES", selectedTile.position);
        connectionManager.sendRequestForHighlight(high);

        tile.highlightGreen();
    }


    public void setInitialConditions(){
        for (int y = 0; y < 8; ++y){
            for (int x = 0; x < 8; ++x){
                tiles[y][x] = new TileView(new Vector(x, y), this, TILE_WIDTH, TILE_HEIGHT);
                grid.add(tiles[y][x].getRoot(), x, y);
                if (y <= 1 || y >= 6){
                    Colour col = ( y <= 1 ? Colour.BLACK : Colour.WHITE);
                    PieceType type;
                    if (y == 1 || y == 6){
                        type = PieceType.PAWN;
                    }
                    else{
                        switch (x){
                            case 7:
                            case 0:{
                                type = PieceType.ROOK;
                                break;
                            }
                            case 6:
                            case 1:{
                                type = PieceType.KNIGHT;
                                break;
                            }
                            case 5:
                            case 2:{
                                type = PieceType.BISHOP;
                                break;
                            }
                            case 3:{
                                type = PieceType.QUEEN;
                                break;
                            }
                            default:{
                                type = PieceType.KING;
                            }

                        }
                    }
                    Piece piece = new Piece(col, type);
                    tiles[y][x].setPiece(piece);
                }
            }
        }
    }

    private void setPiece(Vector position, Piece piece){
        tiles[position.y][position.x].setPiece(piece);
    }

    private void highlightTile(Vector position){
        tiles[position.y][position.x].highlight();
    }


    public GridPane getRoot(){
        return grid;
    }


    public void setConnectionManager(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }
}

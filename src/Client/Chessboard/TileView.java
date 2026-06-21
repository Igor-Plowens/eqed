package Client.Chessboard;

import Client.Piece.Colour;
import Client.Piece.Piece;
import Client.Vector;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;


public class TileView {
    public Vector position;
    private ImageView pieceSprite;
    private Rectangle underlyingColour;
    private Rectangle highlightPart;
    private BoardView manager;

    private StackPane pane;


    private Piece piece;

    private final int TILE_WIDTH;
    private final int TILE_HEIGHT;

    public TileView(Vector position, BoardView boardView, int tileWidth, int tileHeight){
        this.TILE_HEIGHT = tileHeight;
        this.TILE_WIDTH = tileWidth;
        this.position = position;
        this.manager = boardView;


        underlyingColour = new Rectangle(tileWidth, tileHeight);

        if (position.y % 2 == 0){
            if (position.x % 2== 0) underlyingColour.setFill(Color.BEIGE);
            else underlyingColour.setFill(Color.SADDLEBROWN);
        }
        else{
            if (position.x % 2== 0) underlyingColour.setFill(Color.SADDLEBROWN);
            else underlyingColour.setFill(Color.BEIGE);
        }

        highlightPart = new Rectangle(tileWidth, tileHeight);
        highlightPart.setFill(Color.TRANSPARENT);

        pane = new StackPane();
        pane.getChildren().add(underlyingColour);
        pane.getChildren().add(highlightPart);

        pane.setOnMouseClicked(e-> {
            boardView.selectTile(this);
        });
    }

    public void setPiece(Piece piece){
        pane.getChildren().clear();
        pane.getChildren().add(underlyingColour);
        pane.getChildren().add(highlightPart);
        if (piece == null){
            this.piece = null;
            return;
        }

        this.piece = new Piece(piece.colour, piece.type);
        pieceSprite = getPieceSprite(piece);
        pane.getChildren().add(pieceSprite);

    }
    public Piece getPiece(){
        return piece;
    }

    public void highlight(){
        highlightPart.setFill(Color.ORANGE);
    }

    public void highlightGreen(){
        highlightPart.setFill(Color.GREEN);
    }

    public void unHighlight(){
        highlightPart.setFill(Color.TRANSPARENT);
    }


    private ImageView getPieceSprite(Piece piece){
        String filename = new String();
        if (piece.colour == Colour.WHITE){
            filename = filename.concat("w-");
        }
        else{
            filename = filename.concat("b-");
        }
        switch (piece.type){
            case ROOK:
                filename = filename.concat("rook");
                break;
            case KNIGHT:
                filename =filename.concat("knight");
                break;
            case BISHOP:
                filename = filename.concat("bishop");
                break;
            case QUEEN:
                filename = filename.concat("queen");
                break;
            case KING:
                filename = filename.concat("king");
                break;
            case PAWN:
                filename = filename.concat("pawn");
                break;
        }
        filename = filename.concat(".png");
        Image image = new Image(getClass().getResourceAsStream("../../Assets/" + filename));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(TILE_WIDTH);
        imageView.setFitHeight(TILE_HEIGHT);
        imageView.setPreserveRatio(true);
        return imageView;
    }


    public StackPane getRoot(){
        return pane;
    }


//    public void setPiece(Piece piece) {
//        this.piece = piece;
//    }
}

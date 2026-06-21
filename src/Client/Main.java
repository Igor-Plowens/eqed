package Client;

import Client.Chessboard.BoardView;
import Communication.ConnectionManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.Socket;


public class Main extends Application {

    private final int TILE_WIDTH = 80;
    private final int TILE_HEIGHT = 80;
    private BoardView manager;

    //private GridPane grid;
    //private BoardManager manager;
    @Override
    public void start(Stage stage) {
        try{
            BoardView board = new BoardView();
            Socket sock = new Socket("127.0.0.1", 8080);
            ConnectionManager conn = new ConnectionManager(sock, board);
            board.setConnectionManager(conn);


            Thread connectionThread = new Thread(conn);
            connectionThread.setDaemon(true);
            connectionThread.start();

            Scene scene = new Scene(board.getRoot());

            stage.setTitle("Chess Client");
            stage.setScene(scene);
            stage.show();

        }
        catch (IOException exc){
            return;
        }



    }



    public static void main(String[] args) {
        launch(args);
    }
}











package Board;

import java.util.ArrayList;

public class BoardState {
    private Tile[][] state = new Tile[8][8];


    public BoardState(){
        //todo: initial piece setup
    }

    public boolean verifyCoordinates(Vector coords){
        if (coords.x > 7 || coords.x < 0 || coords.y > 7 || coords.y < 0){
            return false;
        }
        return true;
    }
    public Tile getTileByCoords(Vector coords){
        if (!verifyCoordinates(coords)){
            throw new RuntimeException("Invalid coordinates (getTitleByCoords)");
        }
        return state[coords.y][coords.x];
    }

}

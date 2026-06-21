package Client;

public class Vector {
    public Vector(int x, int y){
        this.x = x;
        this.y = y;
    }


    static public boolean compareVectors(Server.Board.Vector arg1, Server.Board.Vector arg2){
        return arg1.x == arg2.x && arg1.y == arg2.y;
    }
    static public Server.Board.Vector addVectors(Server.Board.Vector arg1, Server.Board.Vector arg2){
        return new Server.Board.Vector(arg1.x + arg2.x, arg1.y + arg2.y);
    }

    public void addVector(Server.Board.Vector arg){
        x+= arg.x;
        y+= arg.y;
    }

    public Server.Board.Vector copy(){
        return new Server.Board.Vector(x, y);
    }


    public int x;
    public int y;
}

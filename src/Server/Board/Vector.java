package Server.Board;

public class Vector {
    public Vector(int x, int y){
        this.x = x;
        this.y = y;
    }


    static public boolean compareVectors(Vector arg1, Vector arg2){
        return arg1.x == arg2.x && arg1.y == arg2.y;
    }
    static public Vector addVectors(Vector arg1, Vector arg2){
        return new Vector(arg1.x + arg2.x, arg1.y + arg2.y);
    }

    public void addVector(Vector arg){
        x+= arg.x;
        y+= arg.y;
    }

    public Vector copy(){
        return new Vector(x, y);
    }


    public int x;
    public int y;
}

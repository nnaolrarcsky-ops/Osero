package osero.model;

public interface Osero {

    public int showAreaStatus(int x, int y);

    public void put(int x, int y, int stone);

    public int[][] reverse(int x, int y, int stone);

    public boolean[][] checkSandwiched(int x, int y, int stone);

    public boolean checkPass(int stone);

    public boolean[][] checkPutableArea(int stone);
    
    public void view();

}

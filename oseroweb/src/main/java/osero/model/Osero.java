package osero.model;

public interface Osero {

    public int showAreaStatus(int x, int y);

    public void put(int x, int y, int stone);

    public void reverse(int x, int y);

    public boolean checkSandwiched(int x, int y);

    public boolean checkPass();

    public boolean[][] checkPutableArea(int stone);
    
    public void view();

}

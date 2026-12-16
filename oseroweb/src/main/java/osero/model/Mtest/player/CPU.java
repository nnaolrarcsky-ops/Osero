package osero.model.Mtest.player;

public interface CPU extends Player {
	public int[] putLogic(boolean[][] putableArea);
	
	public int[] putLogic(int[][] board, boolean[][] putableArea);

	public void setStone(int stone);

	public int getStone(); 
}

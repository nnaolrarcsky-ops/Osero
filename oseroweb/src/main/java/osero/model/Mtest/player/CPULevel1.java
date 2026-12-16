package osero.model.Mtest.player;

public class CPULevel1 implements CPU {
	
	private int stone;

	public int getStone() {
		return stone;
	}


	public void setStone(int stone) {
		this.stone = stone;
	}


	@Override
	public int[] selectPoint(int x, int y) {
		// TODO 自動生成されたメソッド・スタブ
		int[] put = {x, y};
		return put;

	}
	
	
	//最弱AI　左上を最優先として配置
	public int[] putLogic(boolean[][] putableArea) {
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				if(putableArea[j][i]) {
					int[] put = {j, i};
					return put;
				}
			}
		}
		return null;
	}


	@Override
	public int[] putLogic(int[][] board, boolean[][] putableArea) {
		// TODO 自動生成されたメソッド・スタブ
		return null;
	}


}

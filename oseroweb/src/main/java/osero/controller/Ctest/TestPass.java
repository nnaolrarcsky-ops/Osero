/*package osero.controller.Ctest;

import osero.model.Mtest.ShouldNotOpenOsero;

public class TestPass {

	public static void main(String[] args) {
		// TODO 自動生成されたメソッド・スタブ
		//CuiOsero co = new CuiOsero();
		ShouldNotOpenOsero sno = new ShouldNotOpenOsero();
		int stone = 1;
		testSurrender(sno.getBoard(), stone);
		System.out.println(sno.checkPass(stone));
		
	}
	
	private static void testSurrender(int[][] board, int stone) {
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				board[i][j] = -stone;
			}
		}
	}

}
*/
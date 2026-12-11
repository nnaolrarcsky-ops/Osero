package osero.model.Mtest;

public class checkPass {
	// 戻り値を boolean に変更した場合
	public boolean checkPass(int[][] osero, int stone) {
				// すでに作ってある checkSandwiched を呼び出して、置ける場所の一覧をもらう
				checkPutableArea cs = new checkPutableArea();
				 // cs. をつけてメソッドを呼び出す
		boolean[][] parea = cs.checkPutableArea(osero, stone);
		
		//checkPutableArea cp = new checkPutableArea();
		//parea = cp.checkPutableArea(osero, stone);
		
				for (int i = 0; i < 8; i++) {
					for (int j = 0; j < 8; j++) {
						if (parea[i][j]) {
							return false; // 1箇所でも置けるなら「パスではない(false)」
						}
					}
				}
				return true; // どこにも置けないなら「パスする(true)」
	}
		
}

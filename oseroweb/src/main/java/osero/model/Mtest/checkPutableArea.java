package osero.model.Mtest;
/*
 * 盤面配列osero[8][8]と手番stone 1or-1を入力すると
 * 配置できる場所parea[8][8]をbooleanで返すメソッド
 * 
 * 例
 * checkPutableArea c = new checkPutableArea();
　*　boolean[8][8] parea = c.checkPutableArea(osero, stone);
 */

public class checkPutableArea {

	public boolean[][] checkPutableArea(int osero[][], int stone) {

		boolean[][] parea = new boolean[8][8];

		int row = 0; // 横方向(x)
		int col = 0; // 縦方向(y)

		for (int j = 0; j < 8; j++) {
			col = j; // 縦方向(y)
			for (int k = 0; k < 8; k++) {
				row = k; // 横方向(x)

				int[] dx = { -1, -1, -1, 0, 0, 1, 1, 1 };
				int[] dy = { -1, 0, 1, -1, 1, -1, 0, 1 };

				for (int d = 0; d < 8; d++) {

					for (int i = 1; i < 8; i++) {

						int nx = row + dx[d] * i;
						int ny = col + dy[d] * i;

						// 盤面の外なら終了
						if (nx < 0 || nx >= 8 || ny < 0 || ny >= 8) {
							break;
						}
						// サーチする位置にすでに駒があれば終了
						if (osero[row][col]!=0) {
							break;
						}

						if (osero[nx][ny] == -stone) { // 相手の石の場合もう1回
							continue;

						} else if (osero[nx][ny] == stone) { // 自分の石の場合
							// 2回目以降なら（間に相手の石がある trueを返せる
							if (i > 1) {
								parea[row][col] = true; // こんな感じで無限ループしたい
								break;
							} else
								break;
						}
						break;
					}

					// ここに石の判定処理を書く
				}
			}
		}
		return parea;
	}
}
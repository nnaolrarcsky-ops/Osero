package osero.model.Mtest;

/*
 * put()の後に配置する
 * put と同じものを入力すると、その位置からひっくり返して盤面osero[8][8]をかえす
 */

public class reverse {
	public int[][] reverse(int osero[][], int x, int y, int stone) {

		int row = x - 1;
		int col = y - 1;

		// boolean[][] rarea = new boolean[8][8]; // ひっくり返すエリア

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

				if (osero[nx][ny] == -stone) { // 相手の石の場合もう1回
					continue;

				} else if (osero[nx][ny] == stone) { // 自分の石の場合
					// 2回目以降なら（間に相手の石がある 相手の石を返せる
					if (i > 1) {
						// 通ってきた石を見つけてひっくり返す
						for (int j = 1; j < i; j++) {
							// rarea[nx - (dx[d] * j)][ny - (dy[d] * j)] = true;
							osero[nx - (dx[d] * j)][ny - (dy[d] * j)] = -osero[nx - (dx[d] * j)][ny - (dy[d] * j)];
						}
						break;
					} else
						break;
				}
				break;
			}
		}
		return osero;
	}
}
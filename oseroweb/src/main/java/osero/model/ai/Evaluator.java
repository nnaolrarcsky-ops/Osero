package osero.model.ai;
import osero.model.CuiOsero;

public class Evaluator implements Evaluat {

	//詳細ポジションの評価値
	private static final int[][] POSITION_VALUE = {
		    { 100, -20, 10,  5,  5, 10, -20, 100 },
		    { -20, -50, -2, -2, -2, -2, -50, -20 },
		    {  10,  -2,  5,  1,  1,  5,  -2,  10 },
		    {   5,  -2,  1,  0,  0,  1,  -2,   5 },
		    {   5,  -2,  1,  0,  0,  1,  -2,   5 },
		    {  10,  -2,  5,  1,  1,  5,  -2,  10 },
		    { -20, -50, -2, -2, -2, -2, -50, -20 },
		    { 100, -20, 10,  5,  5, 10, -20, 100 }
		};
	// 強さ別・局面別の評価重み
	// [強さ][局面][評価項目]
	private static final int[][][] PHASE_WEIGHTS = {

	    // 強さ0：位置評価のみ
	    {
	        {1, 0, 0, 0},
	        {1, 0, 0, 0},
	        {1, 0, 0, 0}
	    },

	    // 強さ1：中級
	    {
	        {3, 5, 0, 2},
	        {3, 3, 1, 4},
	        {2, 1, 8, 6}
	    },

	    // 強さ2：上級
	    {
	        {5, 10, 0, 3},
	        {5, 6, 2, 8},
	        {2, 2, 15, 12}
	    }
	};

	// 盤面評価メソッド
	@Override
	public int evaluateBoard(int[][] board, int stone, int flvl, int wlvl) {

		int positionScore = 0;
		// 64マスの位置評価
		for (int x = 0; x < 8; x++) {

			for (int y = 0; y < 8; y++) {

				// 自分の石なら加点
				if (board[x][y] == stone) {
					positionScore += evaluateMove(x, y, flvl);// useが0以外なら詳細評価
				}

				// 相手の石なら減点
				else if (board[x][y] == -stone) {
					positionScore -= evaluateMove(x, y, flvl);
				}
			}
		}

		// Mobility評価
		int mobilityScore = evaluateMobility(board, stone);	

		int stoneCount = evaluateStoneCount(board, stone);
		// 確定石の評価
		int stable = evaluateStableStones(board, stone);
		
		// 局面に応じた重みを取得
		int[] weight = phaseWeight(wlvl,getGamePhase(board));

		// 各評価項目の重み
		int positionWeight = weight[0];
		int mobilityWeight = weight[1];
		int stoneWeight = weight[2];
		int stableWeight = weight[3];
		
		// 盤面に空きがなければ石の数のみを評価にする
		if (countEmpty(board)== 0) {
			return stoneCount * 10000;
		}else {	
			// 位置の評価
			int score = positionScore * positionWeight;
			// Mobility評価
			if (mobilityWeight != 0) {
				score += mobilityScore * mobilityWeight;
			}
			// 石数評価
			if (stoneWeight != 0) {
				score += stoneCount * stoneWeight;
			}
			// 安定石評価
			if (stableWeight != 0) {
				score += stable * stableWeight;
			}
		return score;
		}
	}	

	// 以下評価用の使用メソッド
	// 盤面の評価
	@Override
	public int evaluateMove(int x, int y, int flvl) {
		
		// useが0以下なら簡易評価
		if (flvl <= 0) { 
			// 角
			if ((x == 0 || x == 7) && (y == 0 || y == 7)) {
				return 100;
			}
			// X打ち
			if ((x == 1 || x == 6) && (y == 1 || y == 6)) {
				return -50;
			}
			// 辺
			if (x == 0 || x == 7 || y == 0 || y == 7) {
				return 20;
			}
			// その他
			return 1;
		// useが1以上なら詳細評価
		}else {				
			return POSITION_VALUE[x][y];			
		}		
	}
	// 石の数を比べて返すメソッド
	@Override
	public int evaluateStoneCount(int[][] board, int stone) {

		// 自分の石
		int myStone = 0;
		// 相手の石
		int opponentStone = 0;

		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {

				if (board[x][y] == stone) {
					myStone++;
				} else if (board[x][y] == -stone) {
					opponentStone++;
				}
			}
		}
		// そのまま石の差が評価として返る
		return myStone - opponentStone;
	}	
	 // 着手可能数を評価する
	@Override
	public int evaluateMobility(int[][] board, int stone) {

		// 自分が置ける場所の数
		int myMoves = countLegalMoves(board, stone);

		// 相手が置ける場所の数
		int opponentMoves = countLegalMoves(board, -stone);

		// 自分と相手の合法手数の差
		return myMoves - opponentMoves;
	}
	// 合法手の数を数える
	private int countLegalMoves(int[][] board, int stone) {

	    // 現在の盤面を取得
	    CuiOsero cui = new CuiOsero(board);

	    // 着手可能な場所を取得
	    boolean[][] area = cui.checkPutableArea(stone);

	    int count = 0;

	    // 盤面全体を確認
	    for (int x = 0; x < 8; x++) {
	        for (int y = 0; y < 8; y++) {

	            if (area[x][y]) {
	                count++;
	            }
	        }
	    }

	    return count;
	}
	// 盤面の進行具合を判断するプログラム。盤面の空きをカウントする。使用する場合は残りが少ないほうが終盤になる
	@Override
	public int countEmpty(int[][] board) {
		int count = 0;
		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {
				if (board[x][y] == 0) {
					count++; // 0の数を数える
				}
			}
		}
		return count;
	}
	// countEmpty()を使って盤面の進行度を読み取って数値を返すメソッド
	@Override
	public int getGamePhase(int[][] board) {

		int empty = countEmpty(board);

		if (empty >= 45) {
			return 0; // 序盤
		}

		else if (empty >= 15) {
			return 1; // 中盤
		}
		else {
			return 2; // 終盤
		}
	}
	// 安定石の評価
	@Override
	public int evaluateStableStones(int[][] board, int stone) {

	    // 安定石を記録する配列
	    boolean[][] stableMap = new boolean[8][8];

	    // 四隅の座標
	    int[][] corners = {
	        {0, 0}, {0, 7},
	        {7, 0}, {7, 7}
	    };

	    // ① 四隅の石を安定石として登録
	    for (int[] corner : corners) {

	        int x = corner[0];
	        int y = corner[1];

	        if (board[x][y] != 0) {
	            stableMap[x][y] = true;
	        }
	    }

	    // ② 調べる4種類の方向
	    int[][] directions = {
	        {0, 1},  // 横方向
	        {1, 0},  // 縦方向
	        {1, 1},  // 右下がりの斜め
	        {1, -1}  // 右上がりの斜め
	    };

	    // 新しい安定石が見つからなくなるまで繰り返す
	    boolean changed;

	    do {

	        changed = false;

	        // 盤面全体を調べる
	        for (int x = 0; x < 8; x++) {
	            for (int y = 0; y < 8; y++) {

	                // 空きマスは調べない
	                if (board[x][y] == 0) {
	                    continue;
	                }

	                // すでに安定石なら調べない
	                if (stableMap[x][y]) {
	                    continue;
	                }

	                // 現在の石の色
	                int color = board[x][y];

	                // 4方向すべてが保護されているか確認
	                boolean stable = true;

	                for (int[] direction : directions) {

	                    int dx = direction[0];
	                    int dy = direction[1];

	                    // その方向の軸が保護されているか確認
	                    if (!isAxisProtected(
	                            board, stableMap,
	                            x, y, color, dx, dy)) {

	                        stable = false;
	                        break;
	                    }
	                }

	                // 4方向すべて保護されていたら安定石に登録
	                if (stable) {

	                    stableMap[x][y] = true;
	                    changed = true;
	                }
	            }
	        }

	    } while (changed);


	    // ③ 安定石の数を集計する
	    int myStable = 0;
	    int opponentStable = 0;

	    for (int i = 0; i < 8; i++) {
	        for (int j = 0; j < 8; j++) {

	            if (stableMap[i][j]) {

	                if (board[i][j] == stone) {
	                    myStable++;
	                } else {
	                    opponentStable++;
	                }
	            }
	        }
	    }

	    // 自分と相手の安定石の差を返す
	    return myStable - opponentStable;
	}

		// 1つの軸方向が保護されているか確認する
		private boolean isAxisProtected(
	        int[][] board,
	        boolean[][] stableMap,
	        int x, int y, int color,
	        int dx, int dy) {

	    // 正方向または反対方向のどちらかが保護されていればよい
	    return hasProtectedRay(
	                board, stableMap, x, y, color, dx, dy)
	            ||
	           hasProtectedRay(
	                board, stableMap, x, y, color, -dx, -dy);
		}

		// 指定した方向に保護されている経路があるか確認する
		private boolean hasProtectedRay(
	        int[][] board,
	        boolean[][] stableMap,
	        int x, int y, int color,
	        int dx, int dy) {

	    // 調べるマスの座標
	    int nx = x + dx;
	    int ny = y + dy;

	    // 盤面の範囲内を調べる
	    while (nx >= 0 && nx < 8 && ny >= 0 && ny < 8) {

	        // 同じ色の石が連続していなければ保護されていない
	        if (board[nx][ny] != color) {
	            return false;
	        }

	        // 既に安定石に到達したら保護されている
	        if (stableMap[nx][ny]) {
	            return true;
	        }

	        // 次のマスへ進む
	        nx += dx;
	        ny += dy;
	    }

	    // 同じ色の石が続いたまま盤面の端に到達した
	    return true;
		}
	// フェーズごとの石の重み
	// フェーズごとの重みを取得
	private int[] phaseWeight(int wlvl, int phase) {

	    // 存在しない強さなら強さ0にする
	    if (wlvl < 0 || wlvl >= PHASE_WEIGHTS.length) {
	        wlvl = 0;
	    }

	    return PHASE_WEIGHTS[wlvl][phase];
	}
}

package osero.model.ai;

public class Evaluator {

	// 合法手を取得するAIクラス
	private final OthelloAI ai = new OthelloAI();

	// Mobilityの評価倍率
	private static final int MOBILITY_WEIGHT = 5;

	// 序盤の重み この3つの評価値を変えることで盤面の
	private static final int OPENING_POSITION_WEIGHT = 5;
	private static final int OPENING_MOBILITY_WEIGHT = 10;
	private static final int OPENING_STONE_WEIGHT = 0;
	// 確定石の重み
	private static final int OPENING_STABLE_WEIGHT = 3;

	// 中盤の重み
	private static final int MIDDLE_POSITION_WEIGHT = 5;
	private static final int MIDDLE_MOBILITY_WEIGHT = 6;
	private static final int MIDDLE_STONE_WEIGHT = 2;

	private static final int MIDDLE_STABLE_WEIGHT = 8;

	// 終盤の重み
	private static final int END_POSITION_WEIGHT = 2;
	private static final int END_MOBILITY_WEIGHT = 2;
	private static final int END_STONE_WEIGHT = 15;

	private static final int END_STABLE_WEIGHT = 12;

	public int evaluateMove(int x, int y) {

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
	}

	// =================================
	// 新方式：64マスの位置評価
	// =================================
	private static final int[][] POSITION_VALUE = {

			{ 100, -20, 10, 5, 5, 10, -20, 100 }, { -20, -50, -2, -2, -2, -2, -50, -20 },
			{ 10, -2, 5, 1, 1, 5, -2, 10 }, { 5, -2, 1, 0, 0, 1, -2, 5 }, { 5, -2, 1, 0, 0, 1, -2, 5 },
			{ 10, -2, 5, 1, 1, 5, -2, 10 }, { -20, -50, -2, -2, -2, -2, -50, -20 }, { 100, -20, 10, 5, 5, 10, -20, 100 }

	};

	// 新方式の評価メソッド
	public int evaluateMove2(int x, int y) {

		return POSITION_VALUE[x][y];

	}

	private int evaluateStoneCount(int[][] board, int stone) {

		int myStone = 0;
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

		return myStone - opponentStone;
	}

	/**
	 * 着手可能数を評価する
	 *
	 * @param board 現在の盤面
	 * @param stone 評価する側の石
	 * @return 自分の合法手数 - 相手の合法手数
	 */
	public int evaluateMobility(int[][] board, int stone) {

		// 自分が置ける場所の数
		int myMoves = ai.getLegalMoves(board, stone).size();

		// 相手が置ける場所の数
		int opponentMoves = ai.getLegalMoves(board, -stone).size();

		// 自分と相手の合法手数の差
		return myMoves - opponentMoves;
	}

	// 盤面の進行具合を判断するプログラム。盤面の空きをカウントする。使用する場合は残りが少ないほうが終盤になる
	private int countEmpty(int[][] board) {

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
	private int getGamePhase(int[][] board) {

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

	// =================================
	// 安定石の簡易評価
	// =================================
	private int evaluateStableStones(int[][] board, int stone) {

		int myStable = 0;
		int opponentStable = 0;

		// 四隅と辺の安定石を確認
		int[][] corners = { { 0, 0 }, { 0, 7 }, { 7, 0 }, { 7, 7 } };

		for (int[] corner : corners) {

			int x = corner[0];
			int y = corner[1];

			int color = board[x][y];

			if (color == 0) {
				continue;
			}

			// 角の石を数える
			if (color == stone) {
				myStable++;
			} else {
				opponentStable++;
			}

			// 横方向の辺
			int dy = (y == 0) ? 1 : -1;

			for (int j = y + dy; j >= 0 && j < 8; j += dy) {

				if (board[x][j] != color) {
					break;
				}

				if (color == stone) {
					myStable++;
				} else {
					opponentStable++;
				}
			}

			// 縦方向の辺
			int dx = (x == 0) ? 1 : -1;

			for (int i = x + dx; i >= 0 && i < 8; i += dx) {

				if (board[i][y] != color) {
					break;
				}

				if (color == stone) {
					myStable++;
				} else {
					opponentStable++;
				}
			}
		}

		return myStable - opponentStable;
	}

	/**
	 * 盤面全体を評価する
	 *
	 * @param board 現在の盤面
	 * @param stone 評価する側の石
	 * @return 評価点
	 */
	public int evaluateBoard(int[][] board, int stone) {

		int score = 0;

		// 盤面の全マスを確認する
		for (int x = 0; x < 8; x++) {

			for (int y = 0; y < 8; y++) {

				// 自分の石なら加点
				if (board[x][y] == stone) {

					score += evaluateMove(x, y);

				}

				// 相手の石なら減点
				else if (board[x][y] == -stone) {

					score -= evaluateMove(x, y);

				}
			}
		}

		return score;
	}

	public int evaluateBoard2(int[][] board, int stone) {

		int score = 0;

		// 盤面の全マスを確認する
		for (int x = 0; x < 8; x++) {

			for (int y = 0; y < 8; y++) {

				// 自分の石なら加点
				if (board[x][y] == stone) {

					score += evaluateMove2(x, y);

				}

				// 相手の石なら減点
				else if (board[x][y] == -stone) {

					score -= evaluateMove2(x, y);

				}
			}
		}

		return score;
	}

	// =================================
	// 第3方式：Mobility評価
	// =================================

	// =================================
	// 第3方式：位置評価 + Mobility
	// =================================

	/**
	 * 位置評価とMobilityを組み合わせる
	 *
	 * @param board 現在の盤面
	 * @param stone 評価する側の石
	 * @return 総合評価点
	 */

	public int evaluateBoard3(int[][] board, int stone) {

		// 64マスの位置評価
		int positionScore = evaluateBoard2(board, stone);

		// Mobility評価
		int mobilityScore = evaluateMobility(board, stone);

		// 2つの評価を合算
		int totalScore = positionScore + mobilityScore * MOBILITY_WEIGHT;

		return totalScore;
	}

	public int evaluateBoard4(int[][] board, int stone) {

		// 各評価項目を計算
		int position = evaluateBoard2(board, stone);

		int mobility = evaluateMobility(board, stone);

		int stoneCount = evaluateStoneCount(board, stone);

		// 局面を判定
		int phase = getGamePhase(board);

		// 重み
		int positionWeight;
		int mobilityWeight;
		int stoneWeight;

		// 序盤
		if (phase == 0) {

			positionWeight = OPENING_POSITION_WEIGHT;
			mobilityWeight = OPENING_MOBILITY_WEIGHT;
			stoneWeight = OPENING_STONE_WEIGHT;
		}

		// 中盤
		else if (phase == 1) {

			positionWeight = MIDDLE_POSITION_WEIGHT;
			mobilityWeight = MIDDLE_MOBILITY_WEIGHT;
			stoneWeight = MIDDLE_STONE_WEIGHT;
		}

		// 終盤
		else {

			positionWeight = END_POSITION_WEIGHT;
			mobilityWeight = END_MOBILITY_WEIGHT;
			stoneWeight = END_STONE_WEIGHT;
		}

		// 総合評価
		return position * positionWeight + mobility * mobilityWeight + stoneCount * stoneWeight;
	}

	public int evaluateBoard5(int[][] board, int stone) {

		// 各評価項目を計算
		int position = evaluateBoard2(board, stone);

		int mobility = evaluateMobility(board, stone);

		int stoneCount = evaluateStoneCount(board, stone);
		// 確定石の評価
		int stable = evaluateStableStones(board, stone);

		// 局面を判定
		int phase = getGamePhase(board);

		// 重み
		int positionWeight;
		int mobilityWeight;
		int stoneWeight;
		int stableWeight;

		// 序盤
		if (phase == 0) {

			positionWeight = OPENING_POSITION_WEIGHT;
			mobilityWeight = OPENING_MOBILITY_WEIGHT;
			stoneWeight = OPENING_STONE_WEIGHT;
			stableWeight = OPENING_STABLE_WEIGHT;
		}

		// 中盤
		else if (phase == 1) {

			positionWeight = MIDDLE_POSITION_WEIGHT;
			mobilityWeight = MIDDLE_MOBILITY_WEIGHT;
			stoneWeight = MIDDLE_STONE_WEIGHT;
			stableWeight = MIDDLE_STABLE_WEIGHT;
		}

		// 終盤
		else {

			positionWeight = END_POSITION_WEIGHT;
			mobilityWeight = END_MOBILITY_WEIGHT;
			stoneWeight = END_STONE_WEIGHT;
			stableWeight = END_STABLE_WEIGHT;
		}

		return
		        position * positionWeight
		        + mobility * mobilityWeight
		        + stoneCount * stoneWeight
		        + stable * stableWeight;
	}

	// =================================
	// 終局時の評価
	// =================================

	public int evaluateFinal(int[][] board, int stone) {

		int score = evaluateStoneCount(board, stone);

		return score * 10000;
	}

}

package osero.model.ai;

import java.util.ArrayList;
import java.util.List;

import osero.model.CuiOsero;

public class OseroAI {
	
    // 盤面評価クラス
    private final Evaluator evaluator = new Evaluator();
    
 // AIが最善手を選択する
    public int[] selectBestMove(
            int[][] board,
            int aiStone,
            int depth,
            int flvl,
            int wlvl
            ) {
    	
    	int alpha = Integer.MIN_VALUE;
    	int beta = Integer.MAX_VALUE;

        // 探索深度は1以上にする
        if (depth < 1) {
            throw new IllegalArgumentException("探索深度は1以上にしてください");
        }

        // AIの合法手を取得
        List<int[]> moves = getLegalMoves(board, aiStone);

        // 合法手がなければパス
        if (moves.isEmpty()) {
            return null;
        }

        // 最大評価値を初期化
        int bestScore = Integer.MIN_VALUE;

        // 最善手を保存する
        int[] bestMove = null;

        // すべての候補手を調べる
        for (int[] move : moves) {

            // 仮想的に石を置いた盤面を作る
            int[][] nextBoard = simulateMove(
                    board,
                    move[0],
                    move[1],
                    aiStone
            );

            // 相手の手番からMinimaxを開始
            int score = minimax(
                    nextBoard,
                    depth - 1,
                    -aiStone,
                    aiStone,
                    false,
                    flvl,
                    wlvl,
                    1,
                    alpha,
                    beta
            );

            // より高い評価値なら最善手を更新
            if (score > bestScore) {

                bestScore = score;
                bestMove = move;
            }
            alpha = Math.max(alpha, bestScore);
        }

        return bestMove;
    }	
	// minmax法を使ってシミュレートする
    
	// Minimax法  
    // 今ここ弄ってるよぉ*************
    @SuppressWarnings("unused")
    private int minimax(
            int[][] board,
            int depth,
            int currentStone,
            int aiStone,
            boolean maximizing,
            int flvl,
            int wlvl,
            int level,
            int alpha,
            int beta) {

        // 現在の手番の合法手を取得
        List<int[]> moves = getLegalMoves(board, currentStone);

        // 合法手がない場合
        if (moves.isEmpty()) {

            // 相手の合法手を取得
            List<int[]> opponentMoves =
                    getLegalMoves(board, -currentStone);

            // 両者とも合法手がなければ終局
            if (opponentMoves.isEmpty()) {

                int finalScore =
                        evaluator.evaluateStoneCount(board, aiStone);

                if (finalScore > 0) {
                    return 1000000 + finalScore;
                }

                if (finalScore < 0) {
                    return -1000000 + finalScore;
                }

                return 0;
            }

            // パスの場合は深度を減らさない
            return minimax(
                    board,
                    depth,
                    -currentStone,
                    aiStone,
                    !maximizing,
                    flvl,
                    wlvl,
                    level + 1,
                    alpha,
                    beta
            );
        }

        // 深度が0なら盤面を評価
        if (depth <= 0) {

            int score = evaluator.evaluateBoard(
                    board,
                    aiStone,
                    flvl,
                    wlvl
            );


            return score;
        }

        // MAX・MINの初期値
        int bestScore = maximizing
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;

        // すべての合法手を探索
        for (int[] move : moves) {

            // 仮想的に石を置いた盤面を作る
            int[][] nextBoard = simulateMove(
                    board,
                    move[0],
                    move[1],
                    currentStone
            );

            // 次の手番を探索
            int score = minimax(
                    nextBoard,
                    depth - 1,
                    -currentStone,
                    aiStone,
                    !maximizing,
                    flvl,
                    wlvl,
                    level + 1,
                    alpha,
                    beta
            );

            // MAXの場合
            if (maximizing) {

                bestScore = Math.max(bestScore, score);

                // αを更新
                alpha = Math.max(alpha, bestScore);

            }

            // MINの場合
            else {

                bestScore = Math.min(bestScore, score);

                // βを更新
                beta = Math.min(beta, bestScore);
            }

            // αβ枝刈り
            if (alpha >= beta) {

                break;
            }
        }

        return bestScore;
    }
	
	// 以下シミュレートに必要なメソッド
	// 合法手を取得する
	public List<int[]> getLegalMoves(int[][] board, int stone) {

		List<int[]> moves = new ArrayList<>();

		// 既存の合法手判定を利用
		CuiOsero cui = new CuiOsero(board);

		boolean[][] area = cui.checkPutableArea(stone);

		// trueの場所をすべて取得
		for (int x = 0; x < 8; x++) {

			for (int y = 0; y < 8; y++) {

				if (area[x][y]) {

					moves.add(new int[] { x, y });

				}
			}
		}

		return moves;
	}

	// 盤面をコピーする
	public int[][] copyBoard(int[][] board) {

		int[][] copy = new int[8][8];

		for (int x = 0; x < 8; x++) {

			for (int y = 0; y < 8; y++) {

				copy[x][y] = board[x][y];

			}
		}

		return copy;
	}

	// 仮想的に石を置く
	public int[][] simulateMove(int[][] board, int x, int y, int stone) {

		// 元の盤面をコピー
		int[][] nextBoard = copyBoard(board);

		// コピーした盤面を操作
		CuiOsero cui = new CuiOsero(nextBoard);

		// 石を置く
		cui.put(x, y, stone);

		// 石を反転
		cui.reverse(x, y, stone);

		return nextBoard;
	}	
}
package osero.model.ai;

import java.util.ArrayList;
import java.util.List;

import osero.model.CuiOsero;

public class OthelloAI {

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
	
	public int[] selectBestMove(
		    int[][] board,
		    int stone
		) {

		    List<int[]> moves = getLegalMoves(board, stone);

		    if (moves.isEmpty()) {
		        return null;
		    }

		    Evaluator evaluator = new Evaluator();

		    int[] bestMove = null;
		    int bestScore = Integer.MIN_VALUE;

		    for (int[] move : moves) {

		        int score = evaluator.evaluateMove(
		            move[0], move[1]
		        );

		        if (score > bestScore) {
		            bestScore = score;
		            bestMove = move;
		        }
		    }

		    return bestMove;
		}
	
	
	
}
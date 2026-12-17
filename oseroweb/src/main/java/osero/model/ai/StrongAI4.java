package osero.model.ai;

import java.util.List;

import osero.model.CuiOsero;

public class StrongAI4 {
	
	// 探索深度
    // AIと相手がそれぞれ1手ずつ読む
    private static final int SEARCH_DEPTH = 3;

    // 合法手を取得するための共通クラス
    private final OthelloAI ai = new OthelloAI();

    // 盤面を評価するクラス
    private final Evaluator evaluator = new Evaluator();


    /**
     * Minimaxを使用してAIの最善手を選ぶ
     *
     * @param board 現在の盤面
     * @param stone AIの石の色（黒=1、白=-1）
     * @param depth 探索する深さ
     * @return 最善手の座標。合法手がなければnull
     */
    public int[] selectBestMove(
            int[][] board,
            int stone) {

        // AIが置ける場所を取得する
        List<int[]> moves = ai.getLegalMoves(board, stone); //getLegalMovesはおける場所を探すメソッド

        // 置ける場所がなければパス
        if (moves.isEmpty()) {
            return null;
        }

        int[] bestMove = null;

        // 最初は最低の評価点にする
        int bestScore = Integer.MIN_VALUE;

        // すべての合法手を調べる
        for (int[] move : moves) {

            // 元の盤面をコピーする
            int[][] nextBoard = ai.copyBoard(board);

            // 仮想的に石を置く
            CuiOsero cui = new CuiOsero(nextBoard);

            cui.put(move[0], move[1], stone);
            cui.reverse(move[0], move[1], stone);

            // 次は相手の手番なのでfalse
            // AIの視点でMinimaxを実行する
            int score = minimax(
                    nextBoard,
                    SEARCH_DEPTH - 1,
                    -stone,
                    stone,
                    false
            );

            // 今までの最高点より高ければ更新
            if (score > bestScore) {

                bestScore = score;
                bestMove = move;
            }
        }

        // 最も評価点が高かった座標を返す
        return bestMove;
    }


    /**
     * Minimax探索
     *
     * @param board 現在の盤面
     * @param depth 残りの探索深度
     * @param currentStone 現在の手番の石
     * @param aiStone 評価の基準となるAIの石
     * @param maximizing MAXかMINか
     * @return AI視点での評価点
     */
    private int minimax(
            int[][] board,
            int depth,
            int currentStone,
            int aiStone,
            boolean maximizing) {

        // 現在の手番で置ける場所を取得
        List<int[]> moves =
                ai.getLegalMoves(board, currentStone);

        // 相手も自分も置けない場合はゲーム終了
        if (moves.isEmpty()) {

            List<int[]> opponentMoves =
                    ai.getLegalMoves(board, -currentStone);

            if (opponentMoves.isEmpty()) {
                return evaluator.evaluateFinal(board, aiStone);
            }

            // 片方だけ置けない場合はパス
            // 手番を交代するが、深さは減らさない
            return minimax(
                    board,
                    depth,
                    -currentStone,
                    aiStone,
                    !maximizing
            );
        }

        // 探索深度が0になったら盤面を評価
        if (depth <= 0) {
            return evaluator.evaluateBoard4(board, aiStone);
        }

        // MAXの場合は最小値から開始
        // MINの場合は最大値から開始
        int bestScore = maximizing
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;

        // すべての合法手を調べる
        for (int[] move : moves) {

            // 盤面をコピーする
            int[][] nextBoard = ai.copyBoard(board);

            // 仮想的に石を置く
            CuiOsero cui = new CuiOsero(nextBoard);

            cui.put(move[0], move[1], currentStone);
            cui.reverse(move[0], move[1], currentStone);

            // 次の手番に切り替えて再帰的に探索
            int score = minimax(
                    nextBoard,
                    depth - 1,
                    -currentStone,
                    aiStone,
                    !maximizing
            );

            // MAXなら大きい評価点を選ぶ
            if (maximizing) {

                bestScore = Math.max(bestScore, score);

            }

            // MINなら小さい評価点を選ぶ
            else {

                bestScore = Math.min(bestScore, score);

            }
        }

        return bestScore;
    }
}
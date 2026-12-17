package osero.model.ai;

import java.util.List;

import osero.model.CuiOsero;

public class StrongAI5 {

    // 探索深度
    // AIと相手がそれぞれ1手ずつ読む
    private static final int SEARCH_DEPTH = 3;

    // 合法手を取得するAIクラス
    private final OthelloAI ai = new OthelloAI();

    // 盤面評価クラス
    private final Evaluator evaluator = new Evaluator();


    /**
     * AIの最善手を選択する
     *
     * @param board 現在の盤面
     * @param stone AIの石（黒=1、白=-1）
     * @return 最善手。合法手がなければnull
     */
    public int[] selectBestMove(
            int[][] board,
            int stone) {

        // 合法手を取得
        List<int[]> moves =
                ai.getLegalMoves(board, stone);

        // 置ける場所がなければパス
        if (moves.isEmpty()) {
            return null;
        }

        int[] bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        // すべての合法手を調べる
        for (int[] move : moves) {

            // 盤面をコピー
            int[][] nextBoard =
                    ai.copyBoard(board);

            // 仮想的に石を置く
            CuiOsero cui = new CuiOsero(nextBoard);

            cui.put(move[0], move[1], stone);
            cui.reverse(move[0], move[1], stone);

            // 相手の手番から探索開始
            int score = minimax(
                    nextBoard,
                    SEARCH_DEPTH - 1,
                    -stone,
                    stone,
                    false
            );

            // 最も高い評価を記録
            if (score > bestScore) {

                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }


    /**
     * Minimax探索
     */
    private int minimax(
            int[][] board,
            int depth,
            int currentStone,
            int aiStone,
            boolean maximizing) {

        // 現在の手番の合法手
        List<int[]> moves =
                ai.getLegalMoves(board, currentStone);

        // 合法手がない場合
        if (moves.isEmpty()) {

            List<int[]> opponentMoves =
                    ai.getLegalMoves(board, -currentStone);

            // 両者とも置けなければゲーム終了
            if (opponentMoves.isEmpty()) {
                return evaluator.evaluateFinal(
                        board, aiStone);
            }

            // パス：深度を減らさず手番だけ変更
            return minimax(
                    board,
                    depth,
                    -currentStone,
                    aiStone,
                    !maximizing
            );
        }

        // 深度が0なら盤面を評価
        if (depth <= 0) {
            return evaluator.evaluateBoard5(
                    board, aiStone);
        }

        // MAX・MINの初期値
        int bestScore = maximizing
                ? Integer.MIN_VALUE
                : Integer.MAX_VALUE;

        // すべての合法手を探索
        for (int[] move : moves) {

            int[][] nextBoard =
                    ai.copyBoard(board);

            CuiOsero cui = new CuiOsero(nextBoard);

            cui.put(move[0], move[1], currentStone);
            cui.reverse(move[0], move[1], currentStone);

            // 次の手番を探索
            int score = minimax(
                    nextBoard,
                    depth - 1,
                    -currentStone,
                    aiStone,
                    !maximizing
            );

            // MAXなら最大値
            if (maximizing) {
                bestScore = Math.max(bestScore, score);
            }

            // MINなら最小値
            else {
                bestScore = Math.min(bestScore, score);
            }
        }

        return bestScore;
    }
}
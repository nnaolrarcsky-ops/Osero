package osero.model.ai;

public class Evaluator {

    public int evaluateMove(int x, int y) {

        // 角
        if ((x == 0 || x == 7) &&
            (y == 0 || y == 7)) {
            return 100;
        }

        // X打ち
        if ((x == 1 || x == 6) &&
            (y == 1 || y == 6)) {
            return -50;
        }

        // 辺
        if (x == 0 || x == 7 ||
            y == 0 || y == 7) {
            return 20;
        }

        // その他
        return 1;
    }
    
    // =================================
    // 新方式：64マスの位置評価
    // =================================
    private static final int[][] POSITION_VALUE = {

        { 100, -20,  10,  5,  5, 10, -20, 100 },
        { -20, -50,  -2, -2, -2, -2, -50, -20 },
        {  10,  -2,   5,  1,  1,  5,  -2,  10 },
        {   5,  -2,   1,  0,  0,  1,  -2,   5 },
        {   5,  -2,   1,  0,  0,  1,  -2,   5 },
        {  10,  -2,   5,  1,  1,  5,  -2,  10 },
        { -20, -50,  -2, -2, -2, -2, -50, -20 },
        { 100, -20,  10,  5,  5, 10, -20, 100 }

    };

    // 新方式の評価メソッド
    public int evaluateMove2(int x, int y) {

        return POSITION_VALUE[x][y];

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
}

package osero.model.Mtest.testdao;

import java.util.ArrayList;
import java.util.List;

public class BoardHistory {

    // 盤面履歴
    private List<int[][]> history = new ArrayList<>();

    // 盤面を履歴に追加
    public void addboard(int[][] board) {

        int[][] copy = new int[8][8];

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                copy[i][j] = board[i][j];
            }
        }

        history.add(copy);
    }
    
    public int[][] addBoard(int[][] board) {

        int[][] copy = new int[8][8];

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                copy[i][j] = board[i][j];
            }
        }

        return copy;
    }

    // 履歴を取得
    public int[][] getBoard(int index) {
        return history.get(index);
    }

    // 履歴の件数を取得
    public int getSize() {
        return history.size();
    }
}

package osero.model.ai;

import java.util.List;

public interface Evaluat {
	// *****************************************************
	// 現状設計段階の下書きで書いているものなので使わなさそうなものは消す
	// *****************************************************
	
	// 盤面評価値 1
	public int evaluateMove(int x, int y,int flvl);
	
	// 石の数の差で評価値を返すメソッド
	public int evaluateStoneCount(int[][] board, int stone);
	
	// 置ける場所の数で評価値を返すメソッド
	public int evaluateMobility(int[][] board, int stone);
	
	// ゲームの進行度を管理するメソッド
	public int countEmpty(int[][] board);
	
	// countEmpty()を使って盤面の進行度を読み取って数値を返すメソッド
	public int getGamePhase(int[][] board);
	
	// 安定石の簡易評価
	public int evaluateStableStones(int[][] board, int stone);
	
	//　ボードの評価を行う。cpuの値によって使うメソッドを変える 使うメソッドはevaluateMove?
	public int evaluateBoard(int[][] board, int stone, int flvl, int wlvl);
	

	

	
}


package osero.model.ai;

import java.util.List;

public interface CPUAI {
	// *****************************************************
	// 現状設計段階の下書きで書いているものなので使わなさそうなものは消す
	// *****************************************************
	
	// stoneを入力するとCPUが思考し、特定座標と返った石が置いてある全座標を1, 0, -1で表して返すメソッド　 
	public int[][] executecpu(int stone, int cpu);
	
	// 盤面評価値 1
	public int evaluateMove(int x, int y);
	
	// 盤面評価値 2
	public int evaluateMove2(int x, int y);
	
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
	
	// 終局時の評価 先読みで使う
	public int evaluateFinal(int[][] board, int stone);
	
	//　ボードの評価を行う。cpuの値によって使うメソッドを変える 使うメソッドはevaluateMove?
	public int evaluateBoard(int[][] board, int stone, int cpu);
	
//	// 各評価項目の計算にこれを使ってたよ
//	int position = evaluateBoard2(board, stone);
//
//	int mobility = evaluateMobility(board, stone);
//
//	int stoneCount = evaluateStoneCount(board, stone);
//	
//	int phase = getGamePhase(board);
	
	
    // Minimaxを使用してAIの最善手を選ぶ
    public int[] selectBestMove(int[][] board,int stone, int cpu);
    
    // ここからはオセロAI
 // CUIオセロを使用して合法手を取得する
 	public List<int[]> getLegalMoves(int[][] board, int stone);
 	
 // 盤面をコピーする
 	public int[][] copyBoard(int[][] board);
 	
 // 仮想的に石を置く
 	public int[][] simulateMove(int[][] board, int x, int y, int stone);
 	
 	// よく分からない
	public int[] selectBestMove(int[][] board, int stone);
	
}


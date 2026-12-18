package trashbox;

import osero.model.Osero;
import osero.model.Mtest.View;
import osero.model.Mtest.checkPass;
import osero.model.Mtest.checkPutableArea;
import osero.model.Mtest.checkSandwiched;
import osero.model.Mtest.put;
import osero.model.Mtest.reverse;

public class ShouldNotOpenOsero implements Osero {
	
	private int board[][] = new int[8][8];
	
	public ShouldNotOpenOsero() {
		board = new int[8][8];
		board[3][3] = -1;
		board[3][4] = 1;
		board[4][3] = 1;
		board[4][4] = -1;
	}
	
	public int[][] getBoard() {
		return board;
	}
	
	public void setBoard(int[][] board) {
		this.board = board;
	}

	@Override
	public int showAreaStatus(int x, int y) {
		// TODO 自動生成されたメソッド・スタブ
		return 0;
	}

	@Override
	public void put(int x, int y, int stone) {
		// TODO 自動生成されたメソッド・スタブ
		put p = new put();
		p.put(this.board, null, x, y, stone);
	}

	@Override
	public int[][] reverse(int x, int y, int stone) {
		// TODO 自動生成されたメソッド・スタブ
		reverse rb = new reverse();
		return rb.reverse(board, x, y, stone);
	}

	@Override
	public boolean[][] checkSandwiched(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		checkSandwiched cs = new checkSandwiched();
		return cs.checkSandwiched(this.board, stone);
	}

	@Override
	public boolean checkPass(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		checkPass cp = new checkPass();
		return cp.checkPass(this.board, stone);
	}

	@Override
	public boolean[][] checkPutableArea(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		checkPutableArea cp = new checkPutableArea();
		return cp.checkPutableArea(this.board, stone);
	}

	@Override
	public void view() {
		// TODO 自動生成されたメソッド・スタブ
		View v = new View();
		v.view(this.board);
	}
	
	public String result() {
		int result = 0;
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				result += board[i][j];
			}
		}
		
		if(result > 0) {
			return "黒の勝利";
		}else if(result < 0) {
			return "白の勝利";
		}else {
			return "引き分け";
		}
	}
	
	public int[][] Surrender(int stone) {
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				this.board[i][j] = -stone;
			}
		}
		
		return this.board;
	}

}

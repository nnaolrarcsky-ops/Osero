package osero.model.Mtest.player;

import java.util.ArrayList;
import java.util.List;

import osero.model.CuiOsero;

//没 暴走して勝手に白で埋めてしまう
public class CPULevel3 extends CPULevel2 {
	@Override
	public int[] putLogic(int[][] board, boolean[][] putableArea) {
		// TODO 自動生成されたメソッド・スタブ
		List<int[]> putableList = new ArrayList<int[]>();
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				if(putableArea[j][i]) {
					putableList.add(new int[] {j, i});
				}
			}
		}
		
		if(putableList.isEmpty()) {
			return null;
		}
		
		//System.out.println(putableList.getFirst());
		
		//走査前の盤面を格納
		int[][] virtualBoard = copy(board);
		
		int[] selectpoint = new int[2];
		int maxCount = 0;
		for(int i = 0; i < putableList.size(); i++) {
			board = copy(virtualBoard);
			//System.out.println(board);
			//System.out.println(virtualBoard);
			int[] point = putableList.get(i);
			CuiOsero osero = new CuiOsero(board);
			int x = point[0];
			int y = point[1];
			
			osero.put(x, y, getStone());
			board = osero.reverse(x, y, getStone());
			int count = 0;
			
			for(int j = 0; j < 8; j++) {
				for(int k = 0; k < 8; k++) {
					if(board[k][j] == getStone()) {
						count++;
					}
				}
			}
			
			if(count > maxCount) {
				maxCount = count;
				selectpoint = point;
				System.out.println(maxCount);
			}
		}
		CuiOsero osero = new CuiOsero(virtualBoard);
		return selectpoint;
	}
	
	private int[][] copy(int[][] board) {
		int[][] copy = new int[8][8];
		
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
					copy[j][i] = board[j][i];
			}
		}
		return copy;
	}
}

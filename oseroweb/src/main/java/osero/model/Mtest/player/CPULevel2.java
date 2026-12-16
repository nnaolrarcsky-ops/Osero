package osero.model.Mtest.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CPULevel2 extends CPULevel1 {

	@Override
	public int[] putLogic(boolean[][] putableArea) {
		// TODO 自動生成されたメソッド・スタブ
		List<int[]> putableList = new ArrayList<int[]>();
		for(int i = 0; i < 8; i++) {
			for(int j = 0; j < 8; j++) {
				if(putableArea[j][i]) {
					putableList.add(new int[] {j, i});
				}
			}
		}
		
		if (putableList.isEmpty()) {
			return null;
		}
		
		Random rand = new Random();
		int index;
		if(putableList.size() > 1) {
			index = rand.nextInt(0, (putableList.size() - 1));
		} else {
			index = 0;
		}
		return putableList.get(index);
	}

}

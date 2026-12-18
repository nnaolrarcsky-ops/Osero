package osero.model;

public class CuiOsero implements Osero {
	int[][] osero;

	public CuiOsero(int[][] board) {
	    this.osero = board;
	}
	

	@Override
	public int showAreaStatus(int x, int y) {
		// TODO 自動生成されたメソッド・スタブ
		return 0;
	}

	@Override
	public void put(int x, int y, int stone) {
		osero.model.put p = new osero.model.put();
		p.put(osero, null, x, y, stone);

	}

	@Override
	public int[][] reverse(int x, int y, int stone) {
		// TODO 自動生成されたメソッド・スタブ
		osero.model.reverse r = new osero.model.reverse();
		return r.reverse(osero, x, y, stone);
		

	}

	@Override
	public boolean[][] checkSandwiched(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		osero.model.checkSandwiched c = new osero.model.checkSandwiched();
		return c.checkSandwiched(osero, stone);
	}

	@Override
	public boolean checkPass(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		osero.model.checkPass cp = new osero.model.checkPass();
		return cp.checkPass(osero, stone);

	}

	@Override
	public void view() {
		View v = new View();
		v.view(osero);
		// TODO 自動生成されたメソッド・スタブ
	}

	@Override
	public boolean[][] checkPutableArea(int stone) {
		// TODO 自動生成されたメソッド・スタブ
		osero.model.checkPutableArea cp = new osero.model.checkPutableArea();
		return cp.checkPutableArea(osero, stone);
	}

}

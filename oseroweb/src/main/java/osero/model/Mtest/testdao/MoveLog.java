package osero.model.Mtest.testdao;

import java.util.List;

import osero.model.Mtest.testdto.MoveLogTest;

public interface MoveLog {
	public void insertMove(int x, int y, int user_id);
	
	public List<MoveLogTest> getMoveLog(int game_id);
}

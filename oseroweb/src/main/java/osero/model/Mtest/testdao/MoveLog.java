package osero.model.Mtest.testdao;

import java.sql.SQLException;
import java.util.List;

import osero.model.Mtest.testdto.MoveLogTest;

public interface MoveLog {
	//public void addMove(int userId, int gameId, int moves, int x, int y) throws SQLException;
	
	public List<MoveLogTest> findId(int game_id);

	void addMove(String userId, int gameId, int moves, int x, int y) throws SQLException;
	
	public List<String> getMoveLog(int game_id) throws SQLException;
	
}

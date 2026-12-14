package osero.model.Mtest.testdao;

import java.sql.PreparedStatement;

public class TestGameDAO {
	public void newGame(int user1_id, int user2_id) {
		PreparedStatement statement = "INSERT INTO gameLog(user1_id, user2_id) VALUES(?, ?)";
		statement.setInt(1, user1_id);
		statement.setInt(2, user2_id);
		statement.executeUpdate();
		
	}
}

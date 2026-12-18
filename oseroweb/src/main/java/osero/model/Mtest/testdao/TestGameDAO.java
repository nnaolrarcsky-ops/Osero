package osero.model.Mtest.testdao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import osero.model.Mtest.testdto.GameLogTest;
import osero.model.db.DbConnection;

public class TestGameDAO implements GameLog {
	public GameLogTest newGame(String user1_id, String user2_id) throws SQLException {
		Connection connection = DbConnection.open();
		PreparedStatement statement = connection.prepareStatement("INSERT INTO gamelog(user1_id, user2_id) VALUES(?, ?)");
		statement.setString(1, user1_id);
		statement.setString(2, user2_id);
		statement.executeUpdate();
		
		statement = connection.prepareStatement("SELECT * FROM gamelog WHERE user1_id = ? AND user2_id = ? ORDER BY game_id DESC LIMIT 1");
		statement.setString(1, user1_id);
		statement.setString(2, user2_id);
		ResultSet rs = statement.executeQuery();
		GameLogTest glt = new GameLogTest();
		while(rs.next()) {
			glt.setGame_id(rs.getInt("game_id"));
			glt.setTime(rs.getTimestamp("date"));
			glt.setUser1_id(rs.getString("user1_id"));
			glt.setUser2_id(rs.getString("user2_id"));
			glt.setResult(rs.getInt("result"));
		}
		
		connection.close();
		return glt;
	}

	@Override
	public List<TestGameDAO> viewPlayedLog(int user) {
		// TODO 自動生成されたメソッド・スタブ
		return null;
	}

	@Override
	public void resultUpdate(int result, int game_id) throws SQLException {
		// TODO 自動生成されたメソッド・スタブ
		Connection connection = DbConnection.open();
		PreparedStatement statement = connection.prepareStatement("UPDATE gamelog SET result = ? WHERE game_id = ?");
		statement.setInt(1, result);
		statement.setInt(2, game_id);
		statement.executeUpdate();
		
	}
	
	
}

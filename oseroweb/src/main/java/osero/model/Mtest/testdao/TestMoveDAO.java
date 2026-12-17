package osero.model.Mtest.testdao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import osero.model.Mtest.testdto.MoveLogTest;
import osero.model.db.DbConnection;

public class TestMoveDAO implements MoveLog {
	// 棋譜IDを入れると勝手にリードログを貰い、アレイリストに棋譜を入れて返すメソッドを作る

	// 合計手数を読み取って？for文でその回数くりかえしたい
	private static final String FIND_GAME_LOG = ("SELECT * " // ml.を取ったので、エラーが出たら取る
			+ "FROM gamelog AS gl " + "INNER JOIN movelog AS ml " + "ON gl.game_id = ml.game_id "
			+ "WHERE gl.game_id = ? " + "ORDER BY ml.moves");

	@Override
	public List<MoveLogTest> findId(int id) {
		// TODO 自動生成されたメソッド・スタブ

		List<MoveLogTest> result = new ArrayList<MoveLogTest>(); // resultに棋譜リストを入れる

		try (Connection connection = DbConnection.open();
				PreparedStatement statement = connection.prepareStatement(FIND_GAME_LOG)) {

			// SQLの ? に棋譜IDを代入
			statement.setInt(1, id);

			try (ResultSet rows = statement.executeQuery()) {

				// 検索結果を1行ずつリストに追加
				while (rows.next()) {
					result.add(new MoveLogTest(rows.getInt("move_id"), rows.getInt("game_id"), rows.getString("user_id"),
							rows.getInt("moves"), rows.getInt("x"), rows.getInt("y")));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return result;
	}

	@Override
	public void addMove(String userId, int gameId, int moves, int x, int y) throws SQLException {
		String sql = "INSERT INTO movelog (\"user_id\", \"game_id\", moves, x, y) VALUES (?, ?, ?, ?, ?)";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);
			ps.setInt(2, gameId);
			ps.setInt(3, moves);
			ps.setInt(4, x);
			ps.setInt(5, y);

			ps.executeUpdate();
		}
	}

	@Override
	public List<String> getMoveLog(int game_id) throws SQLException {
		List<String> logList = new ArrayList<>();
		String sql = "SELECT x, y, user_id FROM movelog WHERE \"game_id\" = ?";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, game_id);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					int x = rs.getInt("x");
					int y = rs.getInt("y");
					String[] alphabet = {"a", "b", "c", "d", "e", "f", "g", "h"};
					String user_id = rs.getString("user_id");
					logList.add("(" + y + ", " + alphabet[x] + ")に"+ user_id +"が配置しました");
				}
			}
		}
		return logList;
	}
}

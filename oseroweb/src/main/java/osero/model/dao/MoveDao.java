package osero.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import osero.model.db.DbConnection;

/**
 * プレイヤーがオセロを置いた位置（差し手）を1手ずつ保存・取得するDAO
 */
public class MoveDao {

	/**
	 * 差し手をデータベースに1件追加する（「対局ID」を除外）
	 */
	public void addmove(int userId, int gameId, int x, int y) throws SQLException {
		String sql = "INSERT INTO moves (\"UserID\", \"gameID\", x, y) VALUES (?, ?, ?, ?)";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);
			ps.setInt(2, gameId);
			ps.setInt(3, x);
			ps.setInt(4, y);

			ps.executeUpdate();
		}
	}

	/**
	 * 指定したゲーム（gameID）の差し手履歴を取得する
	 */
	public List<String> readlog(int gameId) throws SQLException {
		List<String> logList = new ArrayList<>();
		String sql = "SELECT x, y FROM moves WHERE \"gameID\" = ?";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, gameId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					int x = rs.getInt("x");
					int y = rs.getInt("y");
					logList.add("(" + x + ", " + y + ")");
				}
			}
		}
		return logList;
	}

	/**
	 * 新しいゲーム用の「gameID」を発行する（現在の最大値 + 1 を返す）
	 */
	public int getNextGameId() throws SQLException {
		String sql = "SELECT COALESCE(MAX(\"gameID\"), 0) + 1 AS next_id FROM moves";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			if (rs.next()) {
				return rs.getInt("next_id");
			}
		}
		return 1;
	}
}
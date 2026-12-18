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
	public void addmove(String userId, int gameId, int x, int y) throws SQLException {
		String sql = "INSERT INTO movelog (\"user_id\", \"game_id\", x, y) VALUES (?, ?, ?, ?)";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);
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
		String sql = "SELECT x, y FROM movelog WHERE \"game_id\" = ?";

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
	 * 0手投了しても gameId が連番で進み続けるようにし、IDが重複しないように更新
	 */
	public int getNextGameId() throws SQLException {
		String sql = "SELECT GREATEST("
				+ "COALESCE((SELECT MAX(\"game_id\") FROM movelog), 0), "
				+ "COALESCE((SELECT MAX(game_id) FROM gamelog), 0)"
				+ ") + 1 AS next_id";
		
		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			if (rs.next()) {
				return rs.getInt("next_id");
			}
		}
		return 1;
	}

	 /**
	  * 指定したゲーム（gameID）の差し手座標（[x, y]）を手番順に取得する（リプレイ用）
	  */
	public List<int[]> getMoves(int gameId) throws SQLException {
		List<int[]> moves = new ArrayList<>();
		String sql = "SELECT x, y FROM movelog WHERE \"game_id\" = ? ORDER BY move_id ASC";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, gameId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					moves.add(new int[] { rs.getInt("x"), rs.getInt("y") });
				}
			}
		}
		return moves;
	}
}
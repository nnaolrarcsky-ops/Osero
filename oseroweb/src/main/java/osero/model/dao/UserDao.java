package osero.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import osero.model.db.DbConnection;

public class UserDao {

	// 1：新規登録
	public void adduser(String userId, String password, String nickname) throws SQLException {
		String sql = "INSERT INTO users (\"UserID\", password, nickname, wins, loses, games_played) VALUES (?, ?, ?, 0, 0, 0)";

		try (Connection con = DbConnection.open(); //データベースへの接続
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);
			ps.setString(2, password);
			ps.setString(3, nickname);

			ps.executeUpdate();
		}
	}

	// 2：ユーザー情報取得
	public Map<String, Object> getUserInfo(String userId) throws SQLException {
		Map<String, Object> userInfo = new HashMap<>();
		String sql = "SELECT \"UserID\", nickname, wins, loses, games_played FROM users WHERE \"UserID\" = ?";
		//Postgre側で大文字小文字を判別するための「\" ~ \"」表記
		try (Connection con = DbConnection.open(); //データベースへの接続
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					userInfo.put("userId", rs.getString("UserID"));
					userInfo.put("nickname", rs.getString("nickname"));
					userInfo.put("wins", rs.getInt("wins"));
					userInfo.put("loses", rs.getInt("loses"));
					userInfo.put("gamesPlayed", rs.getInt("games_played"));
				}
			}
		}
		return userInfo;
	}

	// 3：ログイン確認
	public boolean loginCheck(String userId, String password) throws SQLException {
		String sql = "SELECT \"UserID\" FROM users WHERE \"UserID\" = ? AND password = ?";

		try (Connection con = DbConnection.open(); //データベースへの接続
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);
			ps.setString(2, password);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	// 4：戦績の更新（isWin: 勝ちならtrue, 負けならfalse / isDraw: 引き分けならtrue）
	public void updateStats(String userId, boolean isWin, boolean isDraw) throws SQLException {
		String sql;
		if (isDraw) {
			// 引き分けの場合は総対戦数のみ+1
			sql = "UPDATE users SET games_played = games_played + 1 WHERE \"UserID\" = ?";
		} else if (isWin) {
			// 勝ちの場合は総対戦数と勝利数を+1
			sql = "UPDATE users SET games_played = games_played + 1, wins = wins + 1 WHERE \"UserID\" = ?";
		} else {
			// 負けの場合は総対戦数と敗北数を+1
			sql = "UPDATE users SET games_played = games_played + 1, loses = loses + 1 WHERE \"UserID\" = ?";
		}

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, userId);
			ps.executeUpdate();
		}
	}

	// 5：ランキング集計・取得（勝利数順）
	public List<Map<String, Object>> getRankingList() throws SQLException {
		List<Map<String, Object>> rankingList = new ArrayList<>();
		String sql = "SELECT \"UserID\", nickname, wins, loses, games_played "
				+ "FROM users "
				+ "WHERE \"UserID\" != 'guest' "
				+ "ORDER BY wins DESC, games_played ASC, \"UserID\" ASC";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			int rank = 1;
			while (rs.next()) {
				Map<String, Object> user = new HashMap<>();
				int wins = rs.getInt("wins");
				int gamesPlayed = rs.getInt("games_played");

				// 勝率の計算（0除算を防止）
				double winRate = (gamesPlayed > 0) ? ((double) wins / gamesPlayed * 100.0) : 0.0;

				user.put("rank", rank++);
				user.put("userId", rs.getString("UserID"));
				user.put("nickname", rs.getString("nickname"));
				user.put("wins", wins);
				user.put("loses", rs.getInt("loses"));
				user.put("gamesPlayed", gamesPlayed);
				user.put("winRate", String.format("%.1f", winRate));

				rankingList.add(user);
			}
		}
		return rankingList;
	}
}
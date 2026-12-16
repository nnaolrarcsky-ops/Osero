package osero.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import osero.model.db.DbConnection;

public class UserDao {

	// 1：新規登録
	public void adduser(String userId, String password, String nickname) throws SQLException {
		String sql = "INSERT INTO users (\"UserID\", password, nickname, wins, loses, games_played) VALUES (?, ?, ?, 0, 0, 0)";

		try (Connection con = DbConnection.open();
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

		try (Connection con = DbConnection.open();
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

	//3：ログイン確認
	/**
	 * ログイン認証用：UserIDとpasswordが一致するユーザーがいればtrueを返す
	 */
	public boolean loginCheck(String userId, String password) throws SQLException {
		String sql = "SELECT \"UserID\" FROM users WHERE \"UserID\" = ? AND password = ?";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, userId);
			ps.setString(2, password);

			try (ResultSet rs = ps.executeQuery()) {
				// 1件でもデータが見つかれば認証成功
				return rs.next();
			}
		}
	} 

}

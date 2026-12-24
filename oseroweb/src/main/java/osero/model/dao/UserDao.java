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

	// 1：新規登録(全ての戦績カラムを0で登録)
	public void adduser(String userId, String password, String nickname) throws SQLException {
		String sql = "INSERT INTO users (\"UserID\", password, nickname, wins, loses, games_played, "
				+ "pc1_wins, pc1_plays, pc2_wins, pc2_plays, pc3_wins, pc3_plays, "
				+ "pc4_wins, pc4_plays, pc5_wins, pc5_plays, pc6_wins, pc6_plays, "
				+ "online_wins, online_plays) "
				+ "VALUES (?, ?, ?, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)";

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
	// 既存コードとの互換用：3引数版(オーバーロード)
	public void updateStats(String userId, boolean isWin, boolean isDraw) throws SQLException {
		updateStats(userId, 0, isWin, isDraw);
	}

	// 4：戦績の更新（mode: 0=交互対戦, 1〜6=CPU Lv1〜6, 99=オンライン対戦）
	public void updateStats(String userId, int mode, boolean isWin, boolean isDraw) throws SQLException {
		String sql;

		if (mode >= 1 && mode <= 6) {
			// CPU対戦（Lv1〜Lv6）：COALESCEで万が一NULLでも0として加算
			String winCol = "pc" + mode + "_wins";
			String playCol = "pc" + mode + "_plays";
			if (isWin) {//勝ったら勝利数と対局数に+1
				sql = "UPDATE users SET " + playCol + " = COALESCE(" + playCol + ", 0) + 1, "
						+ winCol + " = COALESCE(" + winCol + ", 0) + 1 WHERE \"UserID\" = ?";
			} else {//負けや引き分けなどは対局数のみに+1
				sql = "UPDATE users SET " + playCol + " = COALESCE(" + playCol + ", 0) + 1 WHERE \"UserID\" = ?";
			}
		} else if (mode == 99) {
			// オンライン対戦
			if (isWin) {//勝ったら勝利数と対局数に+1
				sql = "UPDATE users SET online_plays = COALESCE(online_plays, 0) + 1, "
						+ "online_wins = COALESCE(online_wins, 0) + 1 WHERE \"UserID\" = ?";
			} else {//負けや引き分けなどは対局数のみに+1
				sql = "UPDATE users SET online_plays = COALESCE(online_plays, 0) + 1 WHERE \"UserID\" = ?";
			}
		} else {
			// 交互対戦（mode == 0）
			if (isDraw) {
				sql = "UPDATE users SET games_played = COALESCE(games_played, 0) + 1 WHERE \"UserID\" = ?";
			} else if (isWin) {
				sql = "UPDATE users SET games_played = COALESCE(games_played, 0) + 1, wins = COALESCE(wins, 0) + 1 WHERE \"UserID\" = ?";
			} else {
				sql = "UPDATE users SET games_played = COALESCE(games_played, 0) + 1, loses = COALESCE(loses, 0) + 1 WHERE \"UserID\" = ?";
			}
		}

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, userId);
			ps.executeUpdate();
		}
	}

	// 5：ランキング集計・取得（type: "cpu"=CPU対戦合計, "online"=オンライン対戦, "local"=交互対戦）
	public List<Map<String, Object>> getRankingList(String type) throws SQLException {
	    List<Map<String, Object>> rankingList = new ArrayList<>();
	    String winExpr;
	    String playExpr;

	    if ("cpu".equals(type)) {
	        // CPU対戦（Lv1〜Lv6の合算）
	        winExpr = "(COALESCE(pc1_wins,0) + COALESCE(pc2_wins,0) + COALESCE(pc3_wins,0) + "
	                + "COALESCE(pc4_wins,0) + COALESCE(pc5_wins,0) + COALESCE(pc6_wins,0))";
	        playExpr = "(COALESCE(pc1_plays,0) + COALESCE(pc2_plays,0) + COALESCE(pc3_plays,0) + "
	                 + "COALESCE(pc4_plays,0) + COALESCE(pc5_plays,0) + COALESCE(pc6_plays,0))";
	    } else if ("online".equals(type)) {
	        // オンライン対戦
	        winExpr = "COALESCE(online_wins, 0)";
	        playExpr = "COALESCE(online_plays, 0)";
	    } else {
	        // 交互対戦（デフォルト）
	        winExpr = "COALESCE(wins, 0)";
	        playExpr = "COALESCE(games_played, 0)";
	    }

	    String sql = "SELECT \"UserID\", nickname, " + winExpr + " AS target_wins, " + playExpr + " AS target_plays "
	               + "FROM users "
	               + "WHERE \"UserID\" NOT IN ('guest', 'guest01', 'guest02', 'cpu') "
	               + "ORDER BY target_wins DESC, target_plays ASC, \"UserID\" ASC";

	    try (Connection con = DbConnection.open();
	            PreparedStatement ps = con.prepareStatement(sql);
	            ResultSet rs = ps.executeQuery()) {

	        int rank = 1;
	        while (rs.next()) {
	            Map<String, Object> user = new HashMap<>();
	            int wins = rs.getInt("target_wins");
	            int gamesPlayed = rs.getInt("target_plays");
	            int loses = Math.max(0, gamesPlayed - wins); // 引分を含まない概算敗北数

	            double winRate = (gamesPlayed > 0) ? ((double) wins / gamesPlayed * 100.0) : 0.0;

	            user.put("rank", rank++);
	            user.put("userId", rs.getString("UserID"));
	            user.put("nickname", rs.getString("nickname"));
	            user.put("wins", wins);
	            user.put("loses", loses);
	            user.put("gamesPlayed", gamesPlayed);
	            user.put("winRate", String.format("%.1f", winRate));

	            rankingList.add(user);
	        }
	    }
	    return rankingList;
	}
}
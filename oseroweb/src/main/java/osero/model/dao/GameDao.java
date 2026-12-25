package osero.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import osero.model.db.DbConnection;

public class GameDao {

	// 1：対局開始時に「試合中(0)」としてレコードを作成する
	public void startGame(String user1Id, String user2Id) throws SQLException {
		String sql = "INSERT INTO gamelog (date, user1_id, user2_id, result) "
				+ "VALUES (CURRENT_TIMESTAMP, ?, ?, 0) "
				+ "ON CONFLICT (game_id) DO UPDATE SET date = CURRENT_TIMESTAMP, user1_id = EXCLUDED.user1_id, user2_id = EXCLUDED.user2_id, result = 0";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, (user1Id != null && !user1Id.isEmpty()) ? user1Id : "guest");
			ps.setString(2, (user2Id != null && !user2Id.isEmpty()) ? user2Id : "guest");
			ps.executeUpdate();
		}
	}

	// 2：対局終了時に結果コード（1:黒勝ち, -1:白勝ち, 2:引き分け, 3:その他/投了）を更新する
	public void finishGame(int gameId, String user1Id, String user2Id, int resultCode) throws SQLException {
		String sql = "INSERT INTO gamelog (game_id, date, user1_id, user2_id, result) "
				+ "VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?) "
				+ "ON CONFLICT (game_id) DO UPDATE SET date = CURRENT_TIMESTAMP, user1_id = EXCLUDED.user1_id, user2_id = EXCLUDED.user2_id, result = EXCLUDED.result";

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, gameId);
			ps.setString(2, (user1Id != null && !user1Id.isEmpty()) ? user1Id : "guest01");
			ps.setString(3, (user2Id != null && !user2Id.isEmpty()) ? user2Id : "guest02");
			ps.setInt(4, resultCode);
			ps.executeUpdate();
		}
	}

	// 3：ユーザーページ表示用に過去の対局一覧を取得する（試合中(0)は除外・新しい順）
	public List<Map<String, Object>> getKifuList(String userId) throws SQLException {
		List<Map<String, Object>> list = new ArrayList<>();
		String sql = "SELECT game_id, date, user1_id, user2_id, result FROM gamelog "
				+ "WHERE (user1_id = ? OR user2_id = ?) AND result <> 0 "
				+ "ORDER BY date DESC";
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm");

		try (Connection con = DbConnection.open();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, userId);
			ps.setString(2, userId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Map<String, Object> row = new HashMap<>();
					row.put("gameId", rs.getInt("game_id"));
					row.put("playedAt", sdf.format(rs.getTimestamp("date")));
					
					//日時を正常に取得できなかった表示
					java.sql.Timestamp ts = rs.getTimestamp("date");
					row.put("playedAt", (ts != null) ? sdf.format(ts) : "日時不明");
					// 数値コードをUserPage.jsp表示用の文字列に変換
					int resCode = rs.getInt("result");
					String u1 = rs.getString("user1_id");
					boolean isBlack = userId.equals(u1);

					String resultLabel;
					if (resCode == 1) {
						resultLabel = isBlack ? "勝ち" : "負け";
					} else if (resCode == -1) {
						resultLabel = isBlack ? "負け" : "勝ち";
					} else if (resCode == 2) {
						resultLabel = "引き分け";
					} else {
						resultLabel = "その他（投了など）";
					}
					row.put("result", resultLabel);
					list.add(row);
				}
			}
		}
		return list;
	}
}
package osero.model.Mtest.testdao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import osero.dao.DB.DbConnection;
import osero.model.Mtest.testdto.MoveLogTest;

public class TestMoveDAO implements MoveLog {
	// 棋譜IDを入れると勝手にリードログを貰い、アレイリストに棋譜を入れて返すメソッドを作る

	// 合計手数を読み取って？for文でその回数くりかえしたい
	private static final String FIND_GAME_LOG = ("SELECT * " // ml.を取ったので、エラーが出たら取る
			+ "FROM game_log AS gl " + "INNER JOIN move_log AS ml " + "ON gl.game_id = ml.game_id "
			+ "WHERE gl.game_id = ? " + "ORDER BY ml.moves ");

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
					result.add(new MoveLogTest(rows.getInt("move_id"), rows.getInt("game_id"), rows.getInt("user_id"),
							rows.getInt("moves"), rows.getInt("x"), rows.getInt("y")));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return result;
	}

	@Override
	public void insertMove(int x, int y, int user_id) {
		// TODO 自動生成されたメソッド・スタブ
		
	}
}

package osero.model.dao;

import java.sql.SQLException;
import java.util.List;

import osero.model.dto.GameLogTest;

public interface GameLog extends AutoCloseable {
	//新規ゲーム開始
	public GameLogTest newGame(String string, String string2) throws SQLException;
	
	//プレイ履歴表示
	public List<TestGameDAO> viewPlayedLog(int user_id);

	void resultUpdate(int result, int game_id) throws SQLException;
	
	//プレイ状態更新
	//public void resultUpdate(int result) throws SQLException;

}

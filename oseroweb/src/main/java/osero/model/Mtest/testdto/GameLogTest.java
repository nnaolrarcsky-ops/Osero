package osero.model.Mtest.testdto;

import java.io.Serializable;
import java.sql.Timestamp;

public class GameLogTest implements Serializable {
	
	//ゲーム番号
	private int game_id;
	//時刻
	private Timestamp time;
	//先行ユーザID
	private String user1_id;
	//後攻ユーザID
	private String user2_id;
	//試合結果
	private int result;
	// 一例 0:試合中　1:先手勝利 -1: 後手勝利 2:引き分け 3: 異常終了(中断等) 
	
	public int getGame_id() {
		return game_id;
	}
	public void setGame_id(int game_id) {
		this.game_id = game_id;
	}
	public Timestamp getTime() {
		return time;
	}
	public void setTime(Timestamp time) {
		this.time = time;
	}
	public String getUser1_id() {
		return user1_id;
	}
	public void setUser1_id(String user1_id) {
		this.user1_id = user1_id;
	}
	public String getUser2_id() {
		return user2_id;
	}
	public void setUser2_id(String user2_id) {
		this.user2_id = user2_id;
	}
	public int getResult() {
		return result;
	}
	public void setResult(int result) {
		this.result = result;
	}
	
}

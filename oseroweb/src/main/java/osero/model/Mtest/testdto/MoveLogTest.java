package osero.model.Mtest.testdto;

public class MoveLogTest {
	//全ゲームの全手番
	private int move_id;
	//手番が行われたゲームを指定
	private int game_id;
	//駒を配置したユーザ
	private String user_id;
	//そのゲーム内の手番
	private int moves;
	//配置したx座標
	private int x;
	//配置したy座標
	private int y;
	
	
	
	public MoveLogTest(int move_id, int game_id, String user_id, int moves, int x, int y) {
		super();
		this.move_id = move_id;
		this.game_id = game_id;
		this.user_id = user_id;
		this.moves = moves;
		this.x = x;
		this.y = y;
	}
	
	public int getMove_id() {
		return move_id;
	}
	public void setMove_id(int move_id) {
		this.move_id = move_id;
	}
	public int getGame_id() {
		return game_id;
	}
	public void setGame_id(int game_id) {
		this.game_id = game_id;
	}
	public String getUser_id() {
		return user_id;
	}
	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}
	public int getMoves() {
		return moves;
	}
	public void setMoves(int moves) {
		this.moves = moves;
	}
	public int getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public int getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}
	
	
}

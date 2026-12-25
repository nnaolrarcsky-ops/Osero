package osero.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import osero.model.db.DbConnection;
import osero.model.dto.GameLogTest;

public class TestGameDAO implements GameLog {
    /*
     * ゲーム開始
     */
    public GameLogTest newGame(String user1_id, String user2_id) throws SQLException {
        //DB接続
        Connection connection = DbConnection.open();
        //プリペアステートメント生成
        PreparedStatement statement = connection.prepareStatement("INSERT INTO gamelog(user1_id, user2_id) VALUES(?, ?)");
        //代入する変数を代入
        statement.setString(1, user1_id);
        statement.setString(2, user2_id);
        statement.executeUpdate();

        //生成したゲームを呼び出す
        statement = connection.prepareStatement("SELECT * FROM gamelog WHERE user1_id = ? AND user2_id = ? ORDER BY game_id DESC LIMIT 1");
        statement.setString(1, user1_id);
        statement.setString(2, user2_id);
        ResultSet rs = statement.executeQuery();
        //呼び出したゲームをDTOに代入
        GameLogTest glt = new GameLogTest();
        while(rs.next()) {
            glt.setGame_id(rs.getInt("game_id"));
            glt.setTime(rs.getTimestamp("date"));
            glt.setUser1_id(rs.getString("user1_id"));
            glt.setUser2_id(rs.getString("user2_id"));
            glt.setResult(rs.getInt("result"));
        }

        connection.close();
        //DTOを返却
        return glt;
    }

    @Override
    public List<TestGameDAO> viewPlayedLog(int user) {
        // TODO 自動生成されたメソッド・スタブ
        return null;
    }

    @Override
    public void resultUpdate(int result, int game_id) throws SQLException {
        // TODO 自動生成されたメソッド・スタブ
        Connection connection = DbConnection.open();
        PreparedStatement statement = connection.prepareStatement("UPDATE gamelog SET result = ? WHERE game_id = ?");
        statement.setInt(1, result);
        statement.setInt(2, game_id);
        statement.executeUpdate();

    }

    public GameLogTest getGameInfo(int game_id) throws SQLException {
        Connection connection = DbConnection.open();
        //生成したゲームを呼び出す
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM gamelog WHERE game_id = ?");
        statement.setInt(1, game_id);
        ResultSet rs = statement.executeQuery();
        //呼び出したゲームをDTOに代入
        GameLogTest glt = new GameLogTest();
        if(!rs.next()) {
        		glt = null;
        		connection.close(); 
        		return glt;
        }
         do{
            glt.setGame_id(rs.getInt("game_id"));
            glt.setTime(rs.getTimestamp("date"));
            glt.setUser1_id(rs.getString("user1_id"));
            glt.setUser2_id(rs.getString("user2_id"));
            glt.setResult(rs.getInt("result"));
        } while(rs.next());
        connection.close();
        return glt;
    }

    public void findMatch(int game_id, String user_id) throws SQLException {
        Connection connection = DbConnection.open();
        GameLogTest glt = this.getGameInfo(game_id);
        
        String visiter = glt.getUser1_id().equals("visiter") ? "user1_id" : "user2_id";
        System.out.println(visiter);
        String sql = "UPDATE gamelog SET "+ visiter +" = ?, result = 0 WHERE game_id = ?";
        System.out.println(sql);
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, user_id);
        statement.setInt(2, game_id);
        statement.executeUpdate();
    }
    
    public GameLogTest reMatchPrepare(String user_id) throws SQLException {
        Connection connection = DbConnection.open();
        //生成したゲームを呼び出す
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM gamelog WHERE (user1_id = ? OR user2_id = ?) AND result = 4 ORDER BY game_id DESC LIMIT 1");
        statement.setString(1, user_id);
        statement.setString(2, user_id);
        ResultSet rs = statement.executeQuery();
        //呼び出したゲームをDTOに代入
        GameLogTest glt = new GameLogTest();
        if(!rs.next()) {
        		glt = null;
        		connection.close(); 
        		return glt;
        }
         do{
            glt.setGame_id(rs.getInt("game_id"));
            glt.setTime(rs.getTimestamp("date"));
            glt.setUser1_id(rs.getString("user1_id"));
            glt.setUser2_id(rs.getString("user2_id"));
            glt.setResult(rs.getInt("result"));
        } while(rs.next());
        connection.close();
        return glt;
    }
    
    public List<GameLogTest> RandomPrepare() throws SQLException {
        Connection connection = DbConnection.open();
        //生成したゲームを呼び出す(result = 5: ランダムマッチ)
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM gamelog WHERE result = 5");

        ResultSet rs = statement.executeQuery();
        //呼び出したゲームをDTOに代入
        GameLogTest glt = new GameLogTest();
        if(!rs.next()) {
        		glt = null;
        		connection.close(); 
        		return null;
        }
        List<GameLogTest> waitingMatchList = new ArrayList<GameLogTest>();
         do{
            glt.setGame_id(rs.getInt("game_id"));
            glt.setTime(rs.getTimestamp("date"));
            glt.setUser1_id(rs.getString("user1_id"));
            glt.setUser2_id(rs.getString("user2_id"));
            glt.setResult(rs.getInt("result"));
            waitingMatchList.add(glt);
        } while(rs.next());
        connection.close();
        return waitingMatchList;
    }
    
    public void closeOldMatching(String user_id) throws SQLException {
    		Connection connection = DbConnection.open();
    		PreparedStatement statement = connection.prepareStatement("UPDATE gamelog SET result = 0 WHERE (user1_id = ? OR user2_id = ?) AND (result = 4 OR result = 5)");
    		statement.setString(1, user_id);
    		statement.setString(2, user_id);
    		statement.executeUpdate();
    }


    @Override
    public void close() throws Exception {
        // TODO 自動生成されたメソッド・スタブ
        DbConnection.open().close();

    }

}

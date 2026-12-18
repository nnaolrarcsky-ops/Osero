package osero.model.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
	
	private DbConnection(){		
	}
	
	public static Connection open() throws SQLException{
		//String url = System.getenv("OSERO_DB_URL");
		String url = System.getenv("OSERO_DB_ONLINE_URL");
		String user = System.getenv("OSERO_DB_USER");
		String password = System.getenv("OSERO_DB_PASSWORD");
		
		if(url == null || url.isBlank()
				|| user == null || user.isBlank()
				|| password == null) {
			throw new SQLException("OSERO_DB_URL/OSERO_DB_USER/"+"OSERO_DB_PASSWORDを設定してください");
		}
		
		try {
			Class.forName("org.postgresql.Driver");
		}catch(ClassNotFoundException e) {
			throw new SQLException(
					"PostgreSQL JDBC ドライバーが見つかりません", e);
		}
		return DriverManager.getConnection(url, user, password);
	}
}

package osero.model.Mtest.testdao;

import osero.model.Mtest.testdto.Users;

public interface User {
	public void insertUser(Users user);
	
	public Users getUser(String name);
}

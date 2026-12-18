package osero.model.dao;

import osero.model.dto.Users;

public interface User {
	public void insertUser(Users user);
	
	public Users getUser(String name);
}

package Wzx.rpc.user;

import java.util.List;

import Wzx.rpc.cousumer.param.Response;


public interface UserRemote {
	public Response saveUser(User user);
	public Response saveUsers(List<User> userlist);
}

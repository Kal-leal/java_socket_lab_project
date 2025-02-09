package client.model;

public class ClientModel {
    private String username;
    private boolean isLoggedIn = false;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public boolean isLoggedIn() { return isLoggedIn; }
    public void setLoggedIn(boolean loggedIn) { isLoggedIn = loggedIn; }
}

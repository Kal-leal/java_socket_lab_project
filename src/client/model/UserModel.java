package client.model;

public class UserModel {
    private String username;
    private boolean isLoggedIn = false;
    private boolean isAdmin = false;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        isLoggedIn = loggedIn;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }


    public void setUser(String username, boolean isAdmin) {
        //send credentials to server
        this.username = username;
        this.isAdmin = isAdmin;
    }

    public void logout() {
        setUsername(null);
        setAdmin(false);
        setLoggedIn(false);
    }
}

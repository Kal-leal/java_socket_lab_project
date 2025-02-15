package client;

public enum Routes {
    LOGIN("login"),
    DASHBOARD("dashboard"),
    CART("cart"),
    TRANSACTION("transaction"),
    CREATE("create"); // For admin

    private final String route;

    Routes(String route) {
        this.route = route;
    }

    public String getRoute() {
        return route;
    }
}

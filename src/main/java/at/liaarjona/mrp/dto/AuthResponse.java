
package at.liaarjona.mrp.dto;

public class AuthResponse {

    private final int userId;
    private final String username;
    private final String token;

    public AuthResponse(int userId, String username, String token) {
        this.userId = userId;
        this.username = username;
        this.token = token;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getToken() {
        return token;
    }
}

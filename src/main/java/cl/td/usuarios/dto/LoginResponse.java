package cl.td.usuarios.dto;

public class LoginResponse {
    private String message;
    private String token;
    private String type = "Bearer";
    private String username;

    public LoginResponse() {
    }

    public LoginResponse(String message, String token, String type, String username) {
        this.message = message;
        this.token = token;
        this.type = type;
        this.username = username;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}

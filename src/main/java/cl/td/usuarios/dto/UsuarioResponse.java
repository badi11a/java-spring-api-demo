package cl.td.usuarios.dto;

public class UsuarioResponse {
    private Long id;
    private String username;
    private String email;
    private String nombre;
    private Boolean activo;

    public UsuarioResponse() {
    }

    public UsuarioResponse(Long id, String username, String email, String nombre, Boolean activo) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.nombre = nombre;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}

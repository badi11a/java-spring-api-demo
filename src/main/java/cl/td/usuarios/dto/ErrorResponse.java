package cl.td.usuarios.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponse {
    private String error;
    private String mensaje;
    private Long timestamp = System.currentTimeMillis();

    public ErrorResponse(String error, String mensaje) {
        this.error = error;
        this.mensaje = mensaje;
        this.timestamp = System.currentTimeMillis();
    }
}

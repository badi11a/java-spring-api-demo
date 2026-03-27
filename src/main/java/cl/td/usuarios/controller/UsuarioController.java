package cl.td.usuarios.controller;

import cl.td.usuarios.dto.*;
import cl.td.usuarios.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = usuarioService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(new ErrorResponse("UNAUTHORIZED", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody CrearUsuarioRequest request) {
        try {
            UsuarioResponse usuario = usuarioService.crearUsuario(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body(new ErrorResponse("BAD_REQUEST", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> obtenerTodos(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            validarToken(authHeader);
            List<UsuarioResponse> usuarios = usuarioService.obtenerTodos();
            return ResponseEntity.ok(usuarios);
        } catch (Exception e) {
            return ResponseEntity.status(403)
                    .body(new ErrorResponse("FORBIDDEN", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            validarToken(authHeader);
            UsuarioResponse usuario = usuarioService.obtenerPorId(id);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.status(403)
                    .body(new ErrorResponse("FORBIDDEN", e.getMessage()));
        }
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> obtenerPorUsername(
            @PathVariable String username,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            validarToken(authHeader);
            UsuarioResponse usuario = usuarioService.obtenerPorUsername(username);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.status(403)
                    .body(new ErrorResponse("FORBIDDEN", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody ActualizarUsuarioRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            validarToken(authHeader);
            UsuarioResponse usuario = usuarioService.actualizar(id, request);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.status(403)
                    .body(new ErrorResponse("FORBIDDEN", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            validarToken(authHeader);
            usuarioService.eliminar(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Usuario eliminado correctamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(403)
                    .body(new ErrorResponse("FORBIDDEN", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("servicio", "Microservicio de Usuarios");
        return ResponseEntity.ok(response);
    }

    private void validarToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Token no proporcionado o formato inválido");
        }

        String token = authHeader.replace("Bearer ", "");
        usuarioService.validarTokenYObtenerUsername(token);
    }
}

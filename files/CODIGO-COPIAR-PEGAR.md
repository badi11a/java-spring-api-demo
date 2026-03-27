# 📝 CÓDIGO LISTO PARA COPIAR Y PEGAR

## 🎯 ESTRUCTURA DE CARPETAS

```
microservicio-usuarios/
├── pom.xml
└── src/main/java/com/example/
    ├── MicroservicioUsuariosApplication.java
    ├── config/
    │   └── SecurityConfig.java
    ├── controller/
    │   └── UsuarioController.java
    ├── dto/
    │   └── (6 clases en 1 archivo DTOs.java)
    ├── model/
    │   └── Usuario.java
    ├── repository/
    │   └── UsuarioRepository.java
    └── service/
        ├── JWTTokenProvider.java
        └── UsuarioService.java
└── src/main/resources/
    └── application.properties
```

---

## 1️⃣ src/main/java/com/example/MicroservicioUsuariosApplication.java

```java
package cl.td.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MicroservicioUsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroservicioUsuariosApplication.class, args);
    }
}
```

---

## 2️⃣ src/main/java/com/example/model/Usuario.java

```java
package cl.td.usuarios.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String password;

    @Column(name = "estado")
    private Boolean activo = true;
}
```

---

## 3️⃣ src/main/java/com/example/repository/UsuarioRepository.java

```java
package cl.td.usuarios.repository;

import cl.td.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByUsername(String username);
    
    Optional<Usuario> findByEmail(String email);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByEmail(String email);
}
```

---

## 4️⃣ src/main/java/com/example/dto/DTOs.java

```java
package cl.td.usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// ==================== LOGIN REQUEST ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    private String username;
    private String password;
}

// ==================== LOGIN RESPONSE ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String message;
    private String token;
    private String type = "Bearer";
    private String username;
}

// ==================== CREAR USUARIO REQUEST ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrearUsuarioRequest {
    private String username;
    private String email;
    private String nombre;
    private String password;
}

// ==================== USUARIO RESPONSE ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String username;
    private String email;
    private String nombre;
    private Boolean activo;
}

// ==================== ACTUALIZAR USUARIO REQUEST ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarUsuarioRequest {
    private String email;
    private String nombre;
}

// ==================== ERROR RESPONSE ====================
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private String error;
    private String mensaje;
    private Long timestamp = System.currentTimeMillis();
}
```

---

## 5️⃣ src/main/java/com/example/service/JWTTokenProvider.java

```java
package cl.td.usuarios.service;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JWTTokenProvider {
    
    private static final String SECRET_KEY = "claveSecretaSuperLargaParaMicroservicioDeUsuarios2024";
    private static final long EXPIRATION_TIME = 3600000; // 1 hora

    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (JwtException e) {
            throw new RuntimeException("Token inválido", e);
        }
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public long getExpirationTime() {
        return EXPIRATION_TIME;
    }
}
```

---

## 6️⃣ src/main/java/com/example/service/UsuarioService.java

```java
package cl.td.usuarios.service;

import cl.td.usuarios.dto.*;
import cl.td.usuarios.model.Usuario;
import cl.td.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JWTTokenProvider jwtTokenProvider;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioResponse crearUsuario(CrearUsuarioRequest request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El usuario ya existe");
        }
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        usuario.setEmail(request.getEmail());
        usuario.setNombre(request.getNombre());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setActivo(true);

        Usuario guardado = usuarioRepository.save(usuario);
        return mapearAResponse(guardado);
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        if (!usuario.getActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        String token = jwtTokenProvider.generateToken(usuario.getUsername());

        return new LoginResponse(
                "Login exitoso",
                token,
                "Bearer",
                usuario.getUsername()
        );
    }

    public List<UsuarioResponse> obtenerTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    public UsuarioResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return mapearAResponse(usuario);
    }

    public UsuarioResponse obtenerPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return mapearAResponse(usuario);
    }

    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (request.getEmail() != null) {
            usuario.setEmail(request.getEmail());
        }
        if (request.getNombre() != null) {
            usuario.setNombre(request.getNombre());
        }

        Usuario actualizado = usuarioRepository.save(usuario);
        return mapearAResponse(actualizado);
    }

    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private UsuarioResponse mapearAResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getActivo()
        );
    }

    public String validarTokenYObtenerUsername(String token) {
        if (!jwtTokenProvider.isTokenValid(token)) {
            throw new RuntimeException("Token inválido o expirado");
        }
        return jwtTokenProvider.getUsernameFromToken(token);
    }
}
```

---

## 7️⃣ src/main/java/com/example/controller/UsuarioController.java

```java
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
```

---

## 8️⃣ src/main/java/com/example/config/SecurityConfig.java

```java
package cl.td.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

## 9️⃣ src/main/resources/application.properties

```properties
spring.application.name=microservicio-usuarios
server.port=8080
server.servlet.context-path=/

spring.datasource.url=jdbc:h2:mem:usuariosdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

logging.level.root=INFO
logging.level.cl.td.usuarios=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

spring.http.encoding.charset=UTF-8
spring.http.encoding.enabled=true
spring.http.encoding.force=true
```

---

## 🔟 pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>cl.td.usuarios</groupId>
    <artifactId>microservicio-usuarios</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <n>Microservicio de Usuarios</n>
    <description>Microservicio REST completo con JWT y BD</description>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.14</version>
        <relativePath/>
    </parent>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt</artifactId>
            <version>0.9.1</version>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## ✅ LISTA DE VERIFICACIÓN

- [ ] Crear carpeta `microservicio-usuarios`
- [ ] Copiar `pom.xml` en la raíz
- [ ] Crear estructura de carpetas
- [ ] Copiar cada clase Java en su carpeta
- [ ] Copiar `application.properties` en `src/main/resources/`
- [ ] Ejecutar: `mvn clean install`
- [ ] Ejecutar: `mvn spring-boot:run`
- [ ] Probar endpoints con curl

---

**¡Listo para crear un microservicio profesional! 🚀**

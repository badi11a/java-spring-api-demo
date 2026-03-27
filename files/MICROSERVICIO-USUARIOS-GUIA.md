# 🏗️ MICROSERVICIO DE USUARIOS - GUÍA COMPLETA

## 📋 Descripción

Este es un **microservicio REST completo** que permite:

✅ **CRUD de Usuarios** - Crear, leer, actualizar, eliminar
✅ **Autenticación JWT** - Login y generación de tokens
✅ **Base de Datos** - Persistencia en H2
✅ **Validación** - Email único, username único
✅ **Encriptación** - Contraseñas con BCrypt
✅ **Endpoints Protegidos** - Solo acceso con token

---

## 🗂️ Estructura del Proyecto

```
microservicio-usuarios/
│
├── src/main/java/com/example/
│   │
│   ├── MicroservicioUsuariosApplication.java
│   │
│   ├── model/
│   │   └── Usuario.java              (Entidad JPA)
│   │
│   ├── dto/
│   │   └── DTOs.java                 (5 DTOs diferentes)
│   │
│   ├── repository/
│   │   └── UsuarioRepository.java    (Data JPA)
│   │
│   ├── service/
│   │   ├── UsuarioService.java       (Lógica de negocio)
│   │   └── JWTTokenProvider.java     (Gestión de JWT)
│   │
│   ├── controller/
│   │   └── UsuarioController.java    (Endpoints REST)
│   │
│   └── config/
│       └── SecurityConfig.java       (Configuración)
│
├── src/main/resources/
│   └── application.properties        (Configuración BD, logging)
│
└── pom.xml                           (Dependencias Maven)
```

---

## 🚀 Instalación Rápida

### Paso 1: Crear estructura

```bash
mkdir microservicio-usuarios
cd microservicio-usuarios

# Crear carpetas
mkdir -p src/main/java/com/example/{model,dto,repository,service,controller,config}
mkdir -p src/main/resources
```

### Paso 2: Copiar archivos

```bash
# Copiar todos los .java en sus carpetas
# Copiar pom.xml en la raíz
# Copiar application.properties en src/main/resources/
```

### Paso 3: Instalar dependencias

```bash
mvn clean install
```

### Paso 4: Ejecutar

```bash
mvn spring-boot:run
```

**Salida esperada:**
```
...
Tomcat started on port(s): 8080 (http)
Started MicroservicioUsuariosApplication in 2.5 seconds
```

---

## 📌 ENDPOINTS DEL MICROSERVICIO

### 🔓 SIN AUTENTICACIÓN

#### 1. **REGISTRAR NUEVO USUARIO**
```http
POST /api/usuarios/register
Content-Type: application/json

{
  "username": "juan123",
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "password": "password123"
}
```

**Respuesta 201 Created:**
```json
{
  "id": 1,
  "username": "juan123",
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "activo": true
}
```

#### 2. **LOGIN Y OBTENER JWT**
```http
POST /api/usuarios/login
Content-Type: application/json

{
  "username": "juan123",
  "password": "password123"
}
```

**Respuesta 200 OK:**
```json
{
  "message": "Login exitoso",
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJqdWFuMTIzIiwiaWF0IjoxNjI0ODE3MjgwLCJleHAiOjE2MjQ4MjA4ODB9.Q-nGh...",
  "type": "Bearer",
  "username": "juan123"
}
```

#### 3. **HEALTH CHECK**
```http
GET /api/usuarios/health
```

**Respuesta:**
```json
{
  "status": "UP",
  "servicio": "Microservicio de Usuarios"
}
```

---

### 🔐 CON AUTENTICACIÓN (Requieren JWT en header)

#### 4. **OBTENER TODOS LOS USUARIOS**
```http
GET /api/usuarios
Authorization: Bearer <TOKEN>
```

**Respuesta 200 OK:**
```json
[
  {
    "id": 1,
    "username": "juan123",
    "email": "juan@example.com",
    "nombre": "Juan Pérez",
    "activo": true
  },
  {
    "id": 2,
    "username": "maria456",
    "email": "maria@example.com",
    "nombre": "María López",
    "activo": true
  }
]
```

#### 5. **OBTENER USUARIO POR ID**
```http
GET /api/usuarios/1
Authorization: Bearer <TOKEN>
```

**Respuesta 200 OK:**
```json
{
  "id": 1,
  "username": "juan123",
  "email": "juan@example.com",
  "nombre": "Juan Pérez",
  "activo": true
}
```

#### 6. **OBTENER USUARIO POR USERNAME**
```http
GET /api/usuarios/username/juan123
Authorization: Bearer <TOKEN>
```

**Respuesta 200 OK:** (igual al anterior)

#### 7. **ACTUALIZAR USUARIO**
```http
PUT /api/usuarios/1
Authorization: Bearer <TOKEN>
Content-Type: application/json

{
  "email": "juannuevo@example.com",
  "nombre": "Juan Carlos Pérez"
}
```

**Respuesta 200 OK:** (Usuario actualizado)

#### 8. **ELIMINAR USUARIO**
```http
DELETE /api/usuarios/1
Authorization: Bearer <TOKEN>
```

**Respuesta 200 OK:**
```json
{
  "mensaje": "Usuario eliminado correctamente"
}
```

---

## 🧪 COMANDOS curl PARA PROBAR

### 1. Registrar usuario

```bash
curl -X POST http://localhost:8080/api/usuarios/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "juan123",
    "email": "juan@example.com",
    "nombre": "Juan Pérez",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "juan123",
    "password": "password123"
  }'
```

### 3. Guardar token en variable

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{"username":"juan123","password":"password123"}' \
  | jq -r '.token')

echo $TOKEN
```

### 4. Obtener todos los usuarios

```bash
curl -X GET http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Obtener usuario por ID

```bash
curl -X GET http://localhost:8080/api/usuarios/1 \
  -H "Authorization: Bearer $TOKEN"
```

### 6. Actualizar usuario

```bash
curl -X PUT http://localhost:8080/api/usuarios/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juannuevo@example.com",
    "nombre": "Juan Nuevo"
  }'
```

### 7. Eliminar usuario

```bash
curl -X DELETE http://localhost:8080/api/usuarios/1 \
  -H "Authorization: Bearer $TOKEN"
```

### 8. Sin token (debe fallar con 403)

```bash
curl -X GET http://localhost:8080/api/usuarios
```

---

## 📊 FLUJO DE UN USUARIO EN EL MICROSERVICIO

```
1️⃣ REGISTRO
   POST /api/usuarios/register
   {username, email, nombre, password}
                ↓
   ✓ Validar username único
   ✓ Validar email único
   ✓ Encriptar contraseña con BCrypt
   ✓ Guardar en BD H2
                ↓
   Respuesta: Usuario creado (201)

2️⃣ LOGIN
   POST /api/usuarios/login
   {username, password}
                ↓
   ✓ Buscar usuario en BD
   ✓ Comparar password con hash
   ✓ Generar JWT (válido 1 hora)
                ↓
   Respuesta: Token JWT (200)

3️⃣ USAR TOKEN
   GET /api/usuarios
   Header: Authorization: Bearer <TOKEN>
                ↓
   ✓ Validar formato del token
   ✓ Verificar firma
   ✓ Extraer username
   ✓ Permitir acceso
                ↓
   Respuesta: Lista de usuarios (200)

4️⃣ TOKEN EXPIRADO (después de 1 hora)
   GET /api/usuarios
   Header: Authorization: Bearer <EXPIRED_TOKEN>
                ↓
   ✗ Token expirado
                ↓
   Respuesta: Forbidden (403)
   → Hacer login otra vez
```

---

## 🔒 COMPONENTES DE SEGURIDAD

### 1. Encriptación de Contraseñas
```java
// BCryptPasswordEncoder
password: "password123"
      ↓
hash: "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36jbMFm2"
```

### 2. JWT (JSON Web Token)
```
Token: eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJqdWFuIiwiaWF0IjoxNjI0ODE3MjgwLCJleHAiOjE2MjQ4MjA4ODB9.Q-nGh...

Partes:
1. Header: eyJhbGciOiJIUzUxMiJ9
   → {"alg":"HS512","typ":"JWT"}

2. Payload: eyJzdWIiOiJqdWFuIiwiaWF0IjoxNjI0ODE3MjgwLCJleHAiOjE2MjQ4MjA4ODB9
   → {"sub":"juan","iat":1624817280,"exp":1624820880}
   
3. Signature: Q-nGh...
   → Verificación de integridad
```

### 3. Validación de Token
```
Request: GET /api/usuarios
         Authorization: Bearer <TOKEN>
              ↓
    ExtractToken → "Bearer " removed
              ↓
    ValidarToken → isTokenValid()
              ↓
    ¿Firma válida? → YES ✓ / NO ✗
              ↓
    ¿Expirado? → NO ✓ / YES ✗
              ↓
    Extraer username
              ↓
    Permitir acceso
```

---

## 📈 CASOS DE USO EN CLASE

### Demo 1: Acceso sin token
```bash
$ curl -X GET http://localhost:8080/api/usuarios

Error:
403 Forbidden
"Token no proporcionado o formato inválido"
```

### Demo 2: Registro y Login
```bash
$ curl -X POST http://localhost:8080/api/usuarios/register ...
# Usuario creado

$ curl -X POST http://localhost:8080/api/usuarios/login ...
# Token generado
```

### Demo 3: Acceso con token
```bash
$ curl -X GET http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer eyJ..."
  
# Lista de usuarios
```

### Demo 4: Token expirado
```bash
# Esperar 1 hora...
$ curl -X GET http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer eyJ..."
  
Error: Token expirado, hacer login de nuevo
```

---

## 📚 COMPONENTES DEL MICROSERVICIO

| Clase | Responsabilidad |
|-------|-----------------|
| `Usuario.java` | Entidad JPA (tabla usuarios) |
| `UsuarioRepository.java` | Acceso a BD (Spring Data JPA) |
| `UsuarioService.java` | Lógica de negocio (CRUD, autenticación) |
| `JWTTokenProvider.java` | Generación y validación de JWT |
| `UsuarioController.java` | Endpoints REST |
| `SecurityConfig.java` | Configuración (BCryptPasswordEncoder) |
| `DTOs.java` | Clases para request/response |

---

## 🔗 CONSOLE H2

La base de datos H2 viene con consola web integrada:

```
URL: http://localhost:8080/h2-console

Credenciales:
Driver: org.h2.Driver
URL: jdbc:h2:mem:usuariosdb
User: sa
Password: (dejar vacío)
```

Consultas útiles:
```sql
SELECT * FROM USUARIOS;
SELECT COUNT(*) FROM USUARIOS;
DELETE FROM USUARIOS WHERE ID = 1;
```

---

## ✅ CHECKLIST PARA LA CLASE

- [ ] Proyecto creado
- [ ] Todos los archivos en su lugar
- [ ] Dependencias instaladas (mvn clean install)
- [ ] Aplicación ejecutándose (puerto 8080)
- [ ] Health check funciona
- [ ] Registro de usuario funciona
- [ ] Login genera token
- [ ] Endpoints protegidos devuelven 403 sin token
- [ ] Endpoints protegidos funcionan con token

---

## 🎓 CONCEPTOS ENSEÑADOS

✅ **JPA/Hibernate** - Mapeo ORM
✅ **Spring Data Repository** - CRUD automático
✅ **DTOs** - Request/Response
✅ **JWT** - Autenticación stateless
✅ **BCrypt** - Encriptación de contraseñas
✅ **Validación** - Unique constraints
✅ **REST API** - Diseño RESTful
✅ **HTTP Status Codes** - 200, 201, 400, 403, 404, etc
✅ **CORS** - Cross-Origin Resource Sharing

---

**¡Microservicio listo para mostrar en clase! 🚀**




package com.finanzasplus;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;

import java.util.Map;

// Controlador de los servicios de registro e inicio de sesión.
@RestController
@RequestMapping("/api/auth")
public class UsuarioController {

    private final JdbcTemplate jdbc;

    // Constructor para conectar con la base de datos.
    public UsuarioController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Servicio para registrar nuevos usuarios.
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrarUsuario(
            @RequestBody Map<String, String> datos) {

        String nombre = datos.get("nombre");
        String correo = datos.get("correo");
        String contrasena = datos.get("contrasena");

        // Validar que los campos no estén vacíos.
        if (nombre == null || nombre.isBlank()
                || correo == null || correo.isBlank()
                || contrasena == null || contrasena.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Todos los campos son obligatorios"));
        }

        // Validar que el correo tenga un formato correcto.
        if (!correo.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El correo no es válido"));
        }

        // Validar que la contraseña tenga al menos 6 caracteres.
        if (contrasena.length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "La contraseña debe tener mínimo 6 caracteres"));
        }

        try {
            // Guardar el usuario en la base de datos.
            String sql = "INSERT INTO USUARIO "
                    + "(nombre, correo, contrasena_hash, fecha_registro, estado) "
                    + "VALUES (?, ?, ?, NOW(), TRUE)";

            jdbc.update(sql, nombre, correo, contrasena);

            return ResponseEntity.status(201)
                    .body(Map.of("mensaje", "Usuario registrado exitosamente"));

        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409)
                    .body(Map.of("mensaje", "El correo ya está registrado"));
        }
    }

    // Servicio para iniciar sesión.
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> iniciarSesion(
            @RequestBody Map<String, String> datos) {

        String correo = datos.get("correo");
        String contrasena = datos.get("contrasena");

        // Validar que se hayan ingresado los datos.
        if (correo == null || correo.isBlank()
                || contrasena == null || contrasena.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Debe ingresar correo y contraseña"));
        }

        // Buscar el usuario y comprobar sus credenciales.
        String sql = "SELECT COUNT(*) FROM USUARIO "
                + "WHERE correo = ? AND contrasena_hash = ? AND estado = TRUE";

        Integer resultado = jdbc.queryForObject(
                sql, Integer.class, correo, contrasena);

        // Devolver el resultado de la autenticación.
        if (resultado != null && resultado > 0) {
            return ResponseEntity.ok(
                    Map.of("mensaje", "Autenticación satisfactoria"));
        }

        return ResponseEntity.status(401)
                .body(Map.of("mensaje", "Error en la autenticación"));
    }
}

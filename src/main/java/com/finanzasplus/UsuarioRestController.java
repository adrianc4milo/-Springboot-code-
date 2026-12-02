
package com.finanzasplus;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final JdbcTemplate jdbc;

    public UsuarioRestController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // GET: Consultar todos los usuarios
    @GetMapping
    public List<Map<String, Object>> consultarUsuarios() {

        String sql = "SELECT id_usuario, nombre, correo, "
                + "fecha_registro, estado FROM USUARIO";

        return jdbc.queryForList(sql);
    }

    // GET: Consultar un usuario por su ID
    @GetMapping("/{id}")
    public ResponseEntity<?> consultarUsuario(@PathVariable int id) {

        String sql = "SELECT id_usuario, nombre, correo, "
                + "fecha_registro, estado FROM USUARIO "
                + "WHERE id_usuario = ?";

        List<Map<String, Object>> usuarios =
                jdbc.queryForList(sql, id);

        if (usuarios.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("mensaje", "Usuario no encontrado"));
        }

        return ResponseEntity.ok(usuarios.get(0));
    }

    // PUT: Actualizar nombre y correo
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> actualizarUsuario(
            @PathVariable int id,
            @RequestBody Map<String, String> datos) {

        String nombre = datos.get("nombre");
        String correo = datos.get("correo");

        if (nombre == null || nombre.isBlank()
                || correo == null || correo.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje",
                            "Nombre y correo son obligatorios"));
        }

        if (!correo.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El correo no es válido"));
        }

        Integer existe = jdbc.queryForObject(
                "SELECT COUNT(*) FROM USUARIO WHERE id_usuario = ?",
                Integer.class, id);

        if (existe == null || existe == 0) {
            return ResponseEntity.status(404)
                    .body(Map.of("mensaje", "Usuario no encontrado"));
        }

        Integer correoDuplicado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM USUARIO "
                + "WHERE correo = ? AND id_usuario <> ?",
                Integer.class, correo, id);

        if (correoDuplicado != null && correoDuplicado > 0) {
            return ResponseEntity.status(409)
                    .body(Map.of("mensaje",
                            "El correo ya está registrado"));
        }

        try {
            String sql = "UPDATE USUARIO SET nombre = ?, correo = ? "
                    + "WHERE id_usuario = ?";

            jdbc.update(sql, nombre, correo, id);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Usuario actualizado exitosamente"));

        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409)
                    .body(Map.of("mensaje", "El correo ya está registrado"));
        }
    }

    // DELETE: Desactivar un usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminarUsuario(
            @PathVariable int id) {

        String sql = "UPDATE USUARIO SET estado = FALSE "
                + "WHERE id_usuario = ? AND estado = TRUE";

        int resultado = jdbc.update(sql, id);

        if (resultado == 0) {
            return ResponseEntity.status(404)
                    .body(Map.of("mensaje",
                            "Usuario no encontrado o ya está inactivo"));
        }

        return ResponseEntity.ok(
                Map.of("mensaje", "Usuario desactivado exitosamente"));
    }
}



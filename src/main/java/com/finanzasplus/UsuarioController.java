

package com.finanzasplus;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

// Controlador encargado del registro y consulta de usuarios.
@RestController
public class UsuarioController {

    private final JdbcTemplate jdbc;

    // Recibe la herramienta para trabajar con MySQL.
    public UsuarioController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Consulta los usuarios registrados.
    @GetMapping("/usuarios")
    public List<Map<String, Object>> consultarUsuarios() {

        String sql = "SELECT id_usuario, nombre, correo FROM USUARIO";

        return jdbc.queryForList(sql);
    }

    // Registra un nuevo usuario.
    @PostMapping("/usuarios")
    public String registrarUsuario(
        @RequestParam("nombre") String nombre,
        @RequestParam("correo") String correo,
        @RequestParam("contrasena") String contrasena) {

        String sql = "INSERT INTO USUARIO "
                + "(nombre, correo, contrasena_hash, fecha_registro, estado) "
                + "VALUES (?, ?, ?, NOW(), TRUE)";

        jdbc.update(sql, nombre, correo, contrasena);

        return "Usuario registrado correctamente";
    }
}

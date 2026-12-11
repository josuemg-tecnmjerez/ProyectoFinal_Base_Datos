package com.empresa.empresasegop.dao;

import com.empresa.empresasegop.config.ConexionBD;
import com.empresa.empresasegop.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    // Consulta la tabla USUARIOS en Oracle de forma segura
    public Usuario autenticar(String username, String password) {
        String sql = "SELECT id_usuario, username, password, rol FROM USUARIOS WHERE username = ? AND password = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();

        if (conn == null) return null;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("rol")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        }
        return null;
    }
}
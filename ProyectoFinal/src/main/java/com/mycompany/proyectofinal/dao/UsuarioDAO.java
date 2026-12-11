/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofinal.dao;

import com.mycompany.proyectofinal.Conection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la tabla Usuarios.
 *
 * @author josue
 */

public class UsuarioDAO {

    private final Connection connection;

    public UsuarioDAO() {
        this(Conection.Conectar());
    }

    public UsuarioDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("La conexion no puede ser nula");
        }
        this.connection = connection;
    }

    public Usuario autenticar(String username, String passwordHash) throws SQLException {
        String sql = "SELECT id_usuario, username, password_hash, rol "
                + "FROM Usuarios WHERE username = ? AND password_hash = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? crearUsuario(resultSet) : null;
            }
        }
    }

    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT id_usuario, username, password_hash, rol "
                + "FROM Usuarios WHERE id_usuario = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUsuario);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? crearUsuario(resultSet) : null;
            }
        }
    }

    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT id_usuario, username, password_hash, rol FROM Usuarios";
        List<Usuario> usuarios = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                usuarios.add(crearUsuario(resultSet));
            }
        }

        return usuarios;
    }

    public int insertar(String username, String passwordHash, String rol) throws SQLException {
        String sql = "INSERT INTO Usuarios (username, password_hash, rol) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, rol);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el id del usuario creado");
    }

    public boolean actualizar(
            int idUsuario, String username, String passwordHash, String rol) throws SQLException {
        String sql = "UPDATE Usuarios SET username = ?, password_hash = ?, rol = ? "
                + "WHERE id_usuario = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, rol);
            statement.setInt(4, idUsuario);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int idUsuario) throws SQLException {
        String sql = "DELETE FROM Usuarios WHERE id_usuario = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            return statement.executeUpdate() == 1;
        }
    }

    private Usuario crearUsuario(ResultSet resultSet) throws SQLException {
        return new Usuario(
                resultSet.getInt("id_usuario"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("rol"));
    }

    public static final class Usuario {

        private final int idUsuario;
        private final String username;
        private final String passwordHash;
        private final String rol;

        public Usuario(int idUsuario, String username, String passwordHash, String rol) {
            this.idUsuario = idUsuario;
            this.username = username;
            this.passwordHash = passwordHash;
            this.rol = rol;
        }

        public int getIdUsuario() {
            return idUsuario;
        }

        public String getUsername() {
            return username;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public String getRol() {
            return rol;
        }
    }
}

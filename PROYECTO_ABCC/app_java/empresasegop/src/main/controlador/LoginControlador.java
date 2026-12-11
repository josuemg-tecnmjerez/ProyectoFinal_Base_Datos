package com.empresa.empresasegop.controlador;

import com.empresa.empresasegop.dao.UsuarioDAO;
import com.empresa.empresasegop.modelo.Usuario;

public class LoginControlador {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario validarAcceso(String username, String password) {
        // Validación básica de campos vacíos
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return null;
        }
        return usuarioDAO.autenticar(username.trim(), password.trim());
    }
}
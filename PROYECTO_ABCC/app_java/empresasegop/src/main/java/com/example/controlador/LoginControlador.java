package com.example.controlador;

import com.example.dao.UsuarioDAO;
import com.example.modelo.Usuario;

public class LoginControlador {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario validarAcceso(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return null;
        }
        return usuarioDAO.autenticar(username.trim(), password.trim());
    }
}

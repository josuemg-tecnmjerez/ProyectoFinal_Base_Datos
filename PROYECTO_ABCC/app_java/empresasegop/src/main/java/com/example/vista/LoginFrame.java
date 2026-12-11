package com.empresa.empresasegop.vista;

import com.empresa.empresasegop.controlador.LoginControlador;
import com.empresa.empresasegop.modelo.Usuario;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private final LoginControlador controlador = new LoginControlador();
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    public LoginFrame() {
        setTitle("Acceso - EMPRESAsegOp");
        setSize(350, 230);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panel.add(txtUsuario);

        panel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        panel.add(new JLabel("")); // Espacio vacío para acomodar el botón
        btnIngresar = new JButton("Ingresar");
        panel.add(btnIngresar);

        add(panel);

        // Permite entrar presionando la tecla Enter
        getRootPane().setDefaultButton(btnIngresar);

        btnIngresar.addActionListener(e -> intentarLogin());
    }

    private void intentarLogin() {
        String user = txtUsuario.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.trim().isEmpty() || pass.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor llena usuario y contraseña.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario usuarioLogueado = controlador.validarAcceso(user, pass);

        if (usuarioLogueado != null) {
            JOptionPane.showMessageDialog(this, "¡Bienvenido " + usuarioLogueado.getUsername() + " (" + usuarioLogueado.getRol() + ")!");
            // En el siguiente paso aquí abriremos tu ventana principal ABCC
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de acceso", JOptionPane.ERROR_MESSAGE);
        }
    }
}
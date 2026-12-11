package com.example.vista;

import com.example.controlador.LoginControlador;
import com.example.modelo.Usuario;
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
        setSize(380, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.add(crearPanelFormulario(), BorderLayout.CENTER);
        add(panel);

        getRootPane().setDefaultButton(btnIngresar);
        btnIngresar.addActionListener(e -> intentarLogin());
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 12));
        panel.setBackground(EstilosUI.FONDO_TARJETA);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));

        panel.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        EstilosUI.estilizarCampoTexto(
                txtUsuario, "Nombre de usuario", false);
        panel.add(txtUsuario);

        panel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        EstilosUI.estilizarCampoTexto(
                txtPassword, "Contraseña", false);
        panel.add(txtPassword);

        panel.add(new JLabel(""));
        btnIngresar = new JButton("Ingresar");
        EstilosUI.estilizarBoton(
                btnIngresar, EstilosUI.PRIMARIO, Color.WHITE);
        panel.add(btnIngresar);
        return panel;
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
            dispose();
            new VentanaPrincipal().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Usuario o contraseña incorrectos, "
                    + "o no hay conexión con Oracle.",
                    "Error de acceso",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
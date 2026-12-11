/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.dao.UsuarioDAO;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Ventana de inicio de sesion.
 *
 * @author josue
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        super("Inicio de sesion");
        configurarVentana();
    }

    private void configurarVentana() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        JButton loginButton = new JButton("Ingresar");

        panel.add(new JLabel("Usuario:"));
        panel.add(usernameField);
        panel.add(new JLabel("Contrasena:"));
        panel.add(passwordField);
        panel.add(new JLabel());
        panel.add(loginButton);

        loginButton.addActionListener(event -> iniciarSesion());

        setContentPane(panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 180);
        setLocationRelativeTo(null);
    }

    private void iniciarSesion() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                UsuarioDAO dao = new UsuarioDAO();
                UsuarioDAO.Usuario u = dao.autenticar(user, pass);
                return (u != null) ? u.getRol() : null;
            }

            @Override
            protected void done() {
                try {
                    String rol = get();
                    if (rol != null) {
                        JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Inicio de sesion correcto. Rol: " + rol);
                    } else {
                        JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Usuario o contrasena incorrectos",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    mostrarError(exception);
                } catch (ExecutionException exception) {
                    mostrarError(exception.getCause());
                }
            }
        };

        worker.execute();
    }

    private void mostrarError(Throwable exception) {
        JOptionPane.showMessageDialog(
                this,
                "No se pudo iniciar sesion: " + exception.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

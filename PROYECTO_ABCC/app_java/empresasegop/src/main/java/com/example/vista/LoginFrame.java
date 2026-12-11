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
        setTitle("Acceso - EMPRESA");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.add(crearPanelImagen(), BorderLayout.WEST);
        panel.add(crearPanelFormulario(), BorderLayout.CENTER);
        add(panel);

        getRootPane().setDefaultButton(btnIngresar);
        btnIngresar.addActionListener(e -> intentarLogin());
    }

    private JPanel crearPanelImagen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(310, 0));
        panel.setBackground(EstilosUI.HEADER);
        panel.setBorder(new EmptyBorder(48, 36, 48, 36));

        JLabel titulo = new JLabel("EMPRESAsegOp");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        panel.add(titulo, BorderLayout.NORTH);

        JLabel espacioImagen = new JLabel(
                "<html><center>ESPACIO PARA IMAGEN<br><br>"
                + "Agrega aquí una imagen corporativa</center></html>");
        espacioImagen.setHorizontalAlignment(SwingConstants.CENTER);
        espacioImagen.setForeground(new Color(203, 213, 225));
        espacioImagen.setFont(new Font("SansSerif", Font.PLAIN, 14));
        espacioImagen.setBorder(BorderFactory.createLineBorder(
                new Color(71, 85, 105), 1, true));
        panel.add(espacioImagen, BorderLayout.CENTER);

        JLabel mensaje = new JLabel("Gestión segura y sencilla");
        mensaje.setForeground(new Color(203, 213, 225));
        panel.add(mensaje, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(EstilosUI.FONDO_TARJETA);
        panel.setBorder(new EmptyBorder(55, 70, 55, 70));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 0);

        JLabel titulo = new JLabel("Iniciar sesión");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        panel.add(titulo, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 35, 0);
        JLabel subtitulo = new JLabel(
                "Ingresa tus datos para acceder al sistema");
        EstilosUI.estilizarEtiquetaSecundaria(subtitulo);
        panel.add(subtitulo, c);

        c.gridy++;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 7, 0);
        panel.add(new JLabel("Usuario"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 18, 0);
        txtUsuario = new JTextField();
        EstilosUI.estilizarCampoTexto(
                txtUsuario, "Nombre de usuario", false);
        txtUsuario.setPreferredSize(new Dimension(310, 42));
        panel.add(txtUsuario, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 7, 0);
        panel.add(new JLabel("Contraseña"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 28, 0);
        txtPassword = new JPasswordField();
        EstilosUI.estilizarCampoTexto(
                txtPassword, "Contraseña", false);
        txtPassword.setPreferredSize(new Dimension(310, 42));
        panel.add(txtPassword, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        btnIngresar = new JButton("Ingresar");
        EstilosUI.estilizarBoton(
                btnIngresar, EstilosUI.PRIMARIO, Color.WHITE);
        btnIngresar.setPreferredSize(new Dimension(310, 44));
        panel.add(btnIngresar, c);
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
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de acceso", JOptionPane.ERROR_MESSAGE);
        }
    }
}
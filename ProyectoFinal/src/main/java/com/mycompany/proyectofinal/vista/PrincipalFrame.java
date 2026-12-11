/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofinal.vista;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Ventana principal del sistema.
 *
 * @author josue
 */
public class PrincipalFrame extends JFrame {

    private final String rol;

    public PrincipalFrame(String rol) {
        super("Sistema de gestion");
        this.rol = rol == null ? "" : rol;
        configurarVentana();
    }

    private void configurarVentana() {
        setJMenuBar(crearMenu());

        JPanel panel = new JPanel(new BorderLayout());
        JLabel bienvenida = new JLabel(
                "Bienvenido al sistema. Rol: " + rol,
                SwingConstants.CENTER);
        panel.add(bienvenida, BorderLayout.CENTER);

        setContentPane(panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    private JMenuBar crearMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuGestion = new JMenu("Gestion");
        JMenuItem alumnosItem = new JMenuItem("Alumnos");
        menuGestion.add(alumnosItem);

        if ("ADMIN".equalsIgnoreCase(rol)) {
            JMenuItem usuariosItem = new JMenuItem("Usuarios");
            menuGestion.add(usuariosItem);
        }

        JMenu menuSesion = new JMenu("Sesion");
        JMenuItem salirItem = new JMenuItem("Salir");
        salirItem.addActionListener(event -> dispose());
        menuSesion.add(salirItem);

        menuBar.add(menuGestion);
        menuBar.add(menuSesion);
        return menuBar;
    }
}

package com.example.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JTabbedPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.border.EmptyBorder;

public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestañas = new JTabbedPane();
    private final PanelDepartamentos panelDepartamentos =
            new PanelDepartamentos();
    private final PanelProyectos panelProyectos = new PanelProyectos();
    private final PanelAsignaciones panelAsignaciones =
            new PanelAsignaciones();
    private final PanelReportes panelReportes = new PanelReportes();

    public VentanaPrincipal() {
        setTitle("EMPRESAsegOp - Panel principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1050, 720);
        setLocationRelativeTo(null);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(EstilosUI.FONDO_GENERAL);
        contenedor.add(crearEncabezado(), BorderLayout.NORTH);
        contenedor.add(pestañas, BorderLayout.CENTER);

        pestañas.addTab("Empleados", crearPanelEmpleados());
        pestañas.addTab("Departamentos", panelDepartamentos);
        pestañas.addTab("Proyectos", panelProyectos);
        pestañas.addTab("Asignaciones y Vista", panelAsignaciones);
        pestañas.addTab("Gráficas y Reportes", panelReportes);
        pestañas.setBackground(EstilosUI.FONDO_GENERAL);
        pestañas.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent evento) {
                if (pestañas.getSelectedComponent() == panelDepartamentos) {
                    // Recarga empleados nuevos antes de usar el combo de director.
                    panelDepartamentos.cargarDniDirectores();
                }
                if (pestañas.getSelectedComponent() == panelProyectos) {
                    // Recarga departamentos nuevos antes de crear proyectos.
                    panelProyectos.recargarCombos();
                }
                if (pestañas.getSelectedComponent() == panelAsignaciones) {
                    // Actualiza empleados, proyectos y datos de todas las tablas.
                    panelAsignaciones.recargarTodo();
                }
                if (pestañas.getSelectedComponent() == panelReportes) {
                    // Actualiza gráficas y bitácora al entrar a reportes.
                    panelReportes.recargarPanel();
                }
            }
        });

        setContentPane(contenedor);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(EstilosUI.HEADER);
        encabezado.setBorder(new EmptyBorder(28, 36, 28, 36));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BorderLayout(0, 8));

        JLabel titulo = new JLabel("EMPRESAsegOp");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitulo = new JLabel("Panel principal de operaciones");
        subtitulo.setForeground(new Color(203, 213, 225));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 15));

        textos.add(titulo, BorderLayout.NORTH);
        textos.add(subtitulo, BorderLayout.CENTER);
        encabezado.add(textos, BorderLayout.WEST);

        JLabel etiqueta = new JLabel("Sistema ABCC");
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
        etiqueta.setOpaque(true);
        etiqueta.setBackground(EstilosUI.SECUNDARIO);
        etiqueta.setBorder(new EmptyBorder(8, 14, 8, 14));
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        encabezado.add(etiqueta, BorderLayout.EAST);

        return encabezado;
    }

    private JPanel crearPanelEmpleados() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel tarjeta = new JPanel(new BorderLayout());
        EstilosUI.estilizarTarjeta(tarjeta, "Módulo Empleados");
        JLabel etiqueta = new JLabel("Módulo Empleados");
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 22));
        etiqueta.setForeground(EstilosUI.TEXTO_PRINCIPAL);
        tarjeta.add(etiqueta, BorderLayout.CENTER);
        panel.add(tarjeta, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                EstilosUI.aplicarTemaGlobal();
                VentanaPrincipal ventana = new VentanaPrincipal();
                ventana.setVisible(true);
            }
        });
    }
}


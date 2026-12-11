package com.example.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class VentanaPrincipal extends JFrame {

    private static final Color FONDO = new Color(244, 247, 252);
    private static final Color NAVY = new Color(17, 24, 39);
    private static final Color TEXTO = new Color(31, 41, 55);
    private static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
    private static final Color TURQUESA = new Color(20, 184, 166);
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color AMBAR = new Color(245, 158, 11);
    private static final Color ROJO = new Color(239, 68, 68);

    public VentanaPrincipal() {
        setTitle("EMPRESAsegOp - Panel principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1050, 720);
        setLocationRelativeTo(null);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(FONDO);
        contenedor.add(crearEncabezado(), BorderLayout.NORTH);
        contenedor.add(crearContenido(), BorderLayout.CENTER);
        setContentPane(contenedor);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(NAVY);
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
        etiqueta.setBackground(TURQUESA);
        etiqueta.setBorder(new EmptyBorder(8, 14, 8, 14));
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        encabezado.add(etiqueta, BorderLayout.EAST);

        return encabezado;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new BorderLayout(0, 24));
        contenido.setBackground(FONDO);
        contenido.setBorder(new EmptyBorder(34, 36, 34, 36));

        JPanel introduccion = new JPanel();
        introduccion.setOpaque(false);
        introduccion.setLayout(new BorderLayout(0, 8));

        JLabel titulo = new JLabel("Funciones del sistema");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));

        JLabel descripcion = new JLabel(
                "Resumen de las operaciones disponibles para la gestión de información.");
        descripcion.setForeground(TEXTO_SECUNDARIO);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));

        introduccion.add(titulo, BorderLayout.NORTH);
        introduccion.add(descripcion, BorderLayout.CENTER);
        contenido.add(introduccion, BorderLayout.NORTH);

        JPanel tarjetas = new JPanel(new GridLayout(2, 2, 22, 22));
        tarjetas.setOpaque(false);
        tarjetas.add(crearTarjeta("01", "Alta", "Registrar nuevos datos en el sistema.", TURQUESA));
        tarjetas.add(crearTarjeta("02", "Baja", "Eliminar registros existentes.", ROJO));
        tarjetas.add(crearTarjeta("03", "Cambio", "Modificar información registrada.", AMBAR));
        tarjetas.add(crearTarjeta("04", "Consulta", "Consultar y revisar los datos disponibles.", AZUL));
        contenido.add(tarjetas, BorderLayout.CENTER);

        JLabel pie = new JLabel("EMPRESAsegOp  |  Gestión segura de información");
        pie.setForeground(TEXTO_SECUNDARIO);
        pie.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pie.setHorizontalAlignment(SwingConstants.RIGHT);
        contenido.add(pie, BorderLayout.SOUTH);

        return contenido;
    }

    private JPanel crearTarjeta(String numero, String titulo, String descripcion, Color acento) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 18));
        tarjeta.setOpaque(false);
        tarjeta.setBorder(new EmptyBorder(26, 26, 26, 26));

        JLabel etiquetaNumero = new JLabel(numero);
        etiquetaNumero.setForeground(acento);
        etiquetaNumero.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BorderLayout(0, 10));

        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setForeground(TEXTO);
        etiquetaTitulo.setFont(new Font("SansSerif", Font.BOLD, 21));

        JLabel etiquetaDescripcion = new JLabel("<html><body style='width: 235px'>" + descripcion + "</body></html>");
        etiquetaDescripcion.setForeground(TEXTO_SECUNDARIO);
        etiquetaDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));

        textos.add(etiquetaTitulo, BorderLayout.NORTH);
        textos.add(etiquetaDescripcion, BorderLayout.CENTER);

        JPanel indicador = new JPanel();
        indicador.setBackground(acento);
        indicador.setPreferredSize(new Dimension(52, 5));

        tarjeta.add(etiquetaNumero, BorderLayout.NORTH);
        tarjeta.add(textos, BorderLayout.CENTER);
        tarjeta.add(indicador, BorderLayout.SOUTH);

        return new TarjetaRedondeada(tarjeta);
    }

    private static class TarjetaRedondeada extends JPanel {

        private final JPanel contenido;

        TarjetaRedondeada(JPanel contenido) {
            this.contenido = contenido;
            setLayout(new BorderLayout());
            setOpaque(false);
            add(contenido, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2d = (Graphics2D) graphics.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            g2d.dispose();
        }
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }
}

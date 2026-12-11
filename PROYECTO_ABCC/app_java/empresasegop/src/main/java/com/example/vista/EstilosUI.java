package com.example.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

/**
 * Colores y estilos comunes de la aplicación.
 * Esta clase solo cambia la apariencia; no contiene lógica de negocio.
 */
public final class EstilosUI {

    public static final Color FONDO_GENERAL = new Color(241, 245, 249);
    public static final Color FONDO_TARJETA = Color.WHITE;
    public static final Color HEADER = new Color(30, 41, 59);
    public static final Color PRIMARIO = new Color(37, 99, 235);
    public static final Color SECUNDARIO = new Color(2, 132, 199);
    public static final Color PELIGRO = new Color(220, 38, 38);
    public static final Color NEUTRO = new Color(226, 232, 240);
    public static final Color BORDE = new Color(203, 213, 225);
    public static final Color TEXTO_PRINCIPAL = new Color(15, 23, 42);
    public static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);

    private static final Font FUENTE_GLOBAL =
            new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FUENTE_NEGRITA =
            new Font("SansSerif", Font.BOLD, 13);

    private EstilosUI() {
        // Clase utilitaria: no se crea ninguna instancia.
    }

    /**
     * Activa FlatLaf y configura los valores visuales generales.
     */
    public static void aplicarTemaGlobal() {
        FlatLightLaf.setup();

        UIManager.put("Button.arc", Integer.valueOf(10));
        UIManager.put("Component.arc", Integer.valueOf(10));
        UIManager.put("TextComponent.arc", Integer.valueOf(10));
        UIManager.put("ScrollBar.width", Integer.valueOf(10));
        UIManager.put("ScrollBar.thumbArc", Integer.valueOf(999));
        UIManager.put("TabbedPane.selectedBackground", FONDO_TARJETA);
        UIManager.put("TabbedPane.underlineColor", PRIMARIO);
        UIManager.put("TabbedPane.tabHeight", Integer.valueOf(36));
        UIManager.put("defaultFont", FUENTE_GLOBAL);
        UIManager.put("Label.font", FUENTE_GLOBAL);
        UIManager.put("Label.foreground", TEXTO_PRINCIPAL);
        UIManager.put("Button.font", FUENTE_NEGRITA);
        UIManager.put("TextField.font", FUENTE_GLOBAL);
        UIManager.put("PasswordField.font", FUENTE_GLOBAL);
        UIManager.put("ComboBox.font", FUENTE_GLOBAL);
        UIManager.put("Table.font", FUENTE_GLOBAL);
        UIManager.put("TableHeader.font", FUENTE_NEGRITA);
    }

    /**
     * Aplica un color, texto en negrita y un cursor de mano al botón.
     */
    public static void estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(FUENTE_NEGRITA);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc:10; borderWidth:0; focusWidth:0; "
                + "margin:8,16,8,16");
    }

    /**
     * Agrega ayuda dentro del campo y opcionalmente el botón de limpiar.
     */
    public static void estilizarCampoTexto(JTextField campo,
                                           String placeholder,
                                           boolean mostrarBotonLimpiar) {
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                placeholder);
        if (mostrarBotonLimpiar) {
            campo.putClientProperty(
                    FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON,
                    Boolean.TRUE);
        }
        campo.setFont(FUENTE_GLOBAL);
        campo.setForeground(TEXTO_PRINCIPAL);
    }

    /**
     * Usa el color corporativo para los textos secundarios.
     */
    public static void estilizarEtiquetaSecundaria(JLabel etiqueta) {
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        etiqueta.setFont(FUENTE_GLOBAL);
    }

    /**
     * Configura una tarjeta blanca con borde suave y título.
     */
    public static void estilizarTarjeta(JPanel panel, String titulo) {
        panel.setBackground(FONDO_TARJETA);
        panel.setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(BORDE, 1, true),
                        titulo,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        FUENTE_NEGRITA,
                        TEXTO_PRINCIPAL),
                new EmptyBorder(8, 8, 8, 8)));
    }

    /**
     * Configura una tabla limpia con encabezado moderno.
     */
    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setFont(FUENTE_GLOBAL);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(TEXTO_PRINCIPAL);
        tabla.getTableHeader().setFont(FUENTE_NEGRITA);
        tabla.getTableHeader().setBackground(NEUTRO);
        tabla.getTableHeader().setForeground(TEXTO_PRINCIPAL);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    /**
     * Aplica el estilo común a un combo de selección.
     */
    public static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(FUENTE_GLOBAL);
        combo.setForeground(TEXTO_PRINCIPAL);
    }

    /**
     * Quita el borde pesado del área de desplazamiento.
     */
    public static void estilizarScroll(JScrollPane scroll) {
        scroll.setBorder(new LineBorder(BORDE, 1, true));
        scroll.getViewport().setBackground(FONDO_TARJETA);
    }
}

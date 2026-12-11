package com.example.vista;

import com.example.controlador.ReporteControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

public class PanelReportes extends JPanel {

    private static final String CONSULTA_BITACORA =
            "SELECT id_log AS ID, dni_emp AS DNI, accion AS ACCION, "
            + "detalle AS DETALLE, "
            + "TO_CHAR(fecha, 'YYYY-MM-DD HH24:MI:SS') AS FECHA "
            + "FROM BITACORA_EMPLEADOS ORDER BY id_log DESC";

    private final ReporteControlador reporteControlador =
            new ReporteControlador();

    private JPanel zonaGraficas;
    private JTable tablaBitacora;
    private ResultSetTableModel modeloBitacora;

    public PanelReportes() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 247, 252));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(crearBarraAcciones(), BorderLayout.NORTH);
        zonaGraficas = new JPanel(new GridLayout(1, 2, 10, 10));
        zonaGraficas.setOpaque(false);
        add(zonaGraficas, BorderLayout.CENTER);
        add(crearTablaBitacora(), BorderLayout.SOUTH);

        recargarPanel();
    }

    private JPanel crearBarraAcciones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton btnActualizar = crearBoton("Actualizar Gráficas");
        JButton btnReporte = crearBoton("Exportar Reporte General (PDF)");
        JButton btnBitacora = crearBoton("Exportar Bitácora Triggers (PDF)");

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                recargarPanel();
            }
        });
        btnReporte.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                exportarReporteGeneral();
            }
        });
        btnBitacora.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                exportarBitacora();
            }
        });

        barra.add(btnActualizar);
        barra.add(btnReporte);
        barra.add(btnBitacora);
        return barra;
    }

    private JPanel crearTablaBitacora() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Bitácora de Triggers"));

        modeloBitacora = crearModelo(CONSULTA_BITACORA);
        tablaBitacora = modeloBitacora == null
                ? new JTable() : new JTable(modeloBitacora);
        tablaBitacora.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaBitacora.setRowHeight(22);
        tablaBitacora.getTableHeader().setReorderingAllowed(false);
        tablaBitacora.setDefaultEditor(Object.class, null);

        JScrollPane scroll = new JScrollPane(tablaBitacora);
        scroll.setPreferredSize(new java.awt.Dimension(0, 170));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(37, 99, 235));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        return boton;
    }

    public void recargarPanel() {
        zonaGraficas.removeAll();
        try {
            JFreeChart barras =
                    reporteControlador.crearGraficaHorasPorProyecto();
            JFreeChart pastel =
                    reporteControlador.crearGraficaProyectosPorDpto();
            zonaGraficas.add(new ChartPanel(barras));
            zonaGraficas.add(new ChartPanel(pastel));
        } catch (SQLException e) {
            zonaGraficas.add(new JLabel(
                    "No se pudieron cargar las gráficas: " + e.getMessage()));
        }
        zonaGraficas.revalidate();
        zonaGraficas.repaint();
        refrescarBitacora();
    }

    private void exportarReporteGeneral() {
        File archivo = elegirArchivo("reporte_empresa.pdf");
        if (archivo == null) {
            return;
        }
        String resultado =
                reporteControlador.exportarReporteGeneralPDF(archivo);
        mostrarResultado(resultado, "Reporte general creado correctamente.");
    }

    private void exportarBitacora() {
        File archivo = elegirArchivo("bitacora_triggers.pdf");
        if (archivo == null) {
            return;
        }
        String resultado =
                reporteControlador.exportarBitacoraPDF(archivo);
        mostrarResultado(resultado, "Bitácora creada correctamente.");
    }

    private File elegirArchivo(String nombreSugerido) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte PDF");
        selector.setSelectedFile(new File(nombreSugerido));
        selector.setFileFilter(new FileNameExtensionFilter(
                "Archivos PDF (*.pdf)", "pdf"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getAbsolutePath() + ".pdf");
        }
        return archivo;
    }

    private void refrescarBitacora() {
        if (modeloBitacora == null) {
            return;
        }
        try {
            modeloBitacora.establecerConsulta(CONSULTA_BITACORA);
        } catch (SQLException e) {
            mostrarError("No se pudo refrescar la bitácora: "
                    + e.getMessage());
        }
    }

    private ResultSetTableModel crearModelo(String consulta) {
        try {
            return new ResultSetTableModel(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la bitácora: " + e.getMessage());
            return null;
        }
    }

    private void mostrarResultado(String resultado, String mensajeExito) {
        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, mensajeExito,
                    "Operación correcta", JOptionPane.INFORMATION_MESSAGE);
        } else {
            mostrarError(resultado);
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje,
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

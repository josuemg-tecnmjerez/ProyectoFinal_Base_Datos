package com.example.controlador;

import com.example.dao.ReporteDAO;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class ReporteControlador {

    private final ReporteDAO reporteDAO = new ReporteDAO();

    public JFreeChart crearGraficaHorasPorProyecto() throws SQLException {
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        Map<String, Double> horas = reporteDAO.obtenerHorasPorProyecto();

        for (Map.Entry<String, Double> registro : horas.entrySet()) {
            datos.addValue(registro.getValue(), "Horas", registro.getKey());
        }

        JFreeChart grafica = ChartFactory.createBarChart(
                "Horas por proyecto",
                "Proyecto",
                "Horas",
                datos);
        grafica.setBackgroundPaint(java.awt.Color.WHITE);
        return grafica;
    }

    public JFreeChart crearGraficaProyectosPorDpto() throws SQLException {
        DefaultPieDataset<String> datos = new DefaultPieDataset<String>();
        Map<String, Integer> proyectos =
                reporteDAO.obtenerProyectosPorDepartamento();

        for (Map.Entry<String, Integer> registro : proyectos.entrySet()) {
            datos.setValue(registro.getKey(), registro.getValue());
        }

        JFreeChart grafica = ChartFactory.createPieChart(
                "Proyectos por departamento",
                datos,
                true,
                true,
                false);
        grafica.setBackgroundPaint(java.awt.Color.WHITE);
        return grafica;
    }

    public String obtenerConsultaBitacora() {
        return reporteDAO.obtenerConsultaBitacora();
    }

    public String exportarReporteGeneralPDF(File archivoDestino) {
        try {
            List<String[]> datos = reporteDAO.obtenerDatosVistaProyectos();
            String[] encabezados = {
                "DNI", "Empleado", "Sueldo", "Proyecto",
                "Departamento", "Horas"
            };
            crearPdf(
                    archivoDestino,
                    "Reporte General de Empleados y Proyectos - EMPRESAsegOp",
                    encabezados,
                    datos);
            return "OK";
        } catch (SQLException e) {
            return "No se pudieron obtener los datos del reporte: "
                    + e.getMessage();
        } catch (Exception e) {
            return "No se pudo crear el PDF: " + e.getMessage();
        }
    }

    public String exportarBitacoraPDF(File archivoDestino) {
        try {
            List<String[]> datos = reporteDAO.obtenerDatosBitacora();
            String[] encabezados = {
                "ID", "DNI", "Acción", "Detalle", "Fecha"
            };
            crearPdf(
                    archivoDestino,
                    "Bitácora de Triggers - EMPRESAsegOp",
                    encabezados,
                    datos);
            return "OK";
        } catch (SQLException e) {
            return "No se pudieron obtener los datos de la bitácora: "
                    + e.getMessage();
        } catch (Exception e) {
            return "No se pudo crear el PDF: " + e.getMessage();
        }
    }

    private void crearPdf(File archivoDestino, String titulo,
                          String[] encabezados, List<String[]> datos)
            throws Exception {
        Document documento = new Document(PageSize.A4.rotate(), 25, 25, 25, 25);
        PdfWriter.getInstance(documento,
                new FileOutputStream(archivoDestino));
        documento.open();

        Font fuenteTitulo = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font fuenteFecha = new Font(Font.HELVETICA, 10, Font.NORMAL);
        Font fuenteEncabezado = new Font(Font.HELVETICA, 9, Font.BOLD);
        Font fuenteDato = new Font(Font.HELVETICA, 8, Font.NORMAL);

        Paragraph tituloPdf = new Paragraph(titulo, fuenteTitulo);
        tituloPdf.setAlignment(Element.ALIGN_CENTER);
        documento.add(tituloPdf);

        SimpleDateFormat formato =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Paragraph fecha = new Paragraph(
                "Fecha de generación: " + formato.format(new Date()),
                fuenteFecha);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        documento.add(fecha);
        documento.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(encabezados.length);
        tabla.setWidthPercentage(100);

        for (String encabezado : encabezados) {
            PdfPCell celda = new PdfPCell(
                    new Phrase(encabezado, fuenteEncabezado));
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }

        for (String[] fila : datos) {
            for (int i = 0; i < encabezados.length; i++) {
                String valor = i < fila.length ? fila[i] : "";
                tabla.addCell(new Phrase(valor == null ? "" : valor,
                        fuenteDato));
            }
        }

        documento.add(tabla);
        documento.close();
    }
}

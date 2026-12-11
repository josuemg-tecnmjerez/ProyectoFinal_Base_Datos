package com.example.controlador;

import com.example.dao.TrabajaEnDAO;
import com.example.modelo.TrabajaEn;
import java.sql.SQLException;

public class TrabajaEnControlador {

    private final TrabajaEnDAO trabajaEnDAO = new TrabajaEnDAO();

    public String agregar(String dniEmpleado, String proyectoSeleccionado,
                          String horasTexto) {
        int numeroProyecto = obtenerNumeroProyecto(proyectoSeleccionado);
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Seleccione un empleado válido.";
        }
        if (numeroProyecto < 1) {
            return "Seleccione un proyecto válido.";
        }

        double horas = validarHoras(horasTexto);
        if (horas < 0) {
            return "Las horas deben ser un número decimal mayor a 0 y máximo 168.";
        }

        try {
            trabajaEnDAO.agregar(
                    new TrabajaEn(dniEmpleado.trim(), numeroProyecto, horas));
            return "OK";
        } catch (SQLException e) {
            return "No se pudo agregar la asignación: " + e.getMessage();
        }
    }

    public String actualizar(String dniEmpleado, String proyectoSeleccionado,
                             String horasTexto) {
        int numeroProyecto = obtenerNumeroProyecto(proyectoSeleccionado);
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Seleccione un empleado válido.";
        }
        if (numeroProyecto < 1) {
            return "Seleccione un proyecto válido.";
        }

        double horas = validarHoras(horasTexto);
        if (horas < 0) {
            return "Las horas deben ser un número decimal mayor a 0 y máximo 168.";
        }

        try {
            trabajaEnDAO.actualizar(
                    new TrabajaEn(dniEmpleado.trim(), numeroProyecto, horas));
            return "OK";
        } catch (SQLException e) {
            return "No se pudo actualizar la asignación: " + e.getMessage();
        }
    }

    public String eliminar(String dniEmpleado, String proyectoSeleccionado) {
        int numeroProyecto = obtenerNumeroProyecto(proyectoSeleccionado);
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Seleccione un empleado válido.";
        }
        if (numeroProyecto < 1) {
            return "Seleccione un proyecto válido.";
        }

        try {
            trabajaEnDAO.eliminar(dniEmpleado.trim(), numeroProyecto);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo eliminar la asignación: " + e.getMessage();
        }
    }

    public String obtenerTotalHoras(String dniEmpleado) {
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Total horas del empleado: 0";
        }
        try {
            double total = trabajaEnDAO.obtenerTotalHorasEmpleado(
                    dniEmpleado.trim());
            return "Total horas del empleado: " + total;
        } catch (SQLException e) {
            return "Total horas del empleado: error";
        }
    }

    private int obtenerNumeroProyecto(String proyectoSeleccionado) {
        if (proyectoSeleccionado == null
                || proyectoSeleccionado.trim().isEmpty()) {
            return -1;
        }
        try {
            String numero = proyectoSeleccionado.split(" - ", 2)[0];
            int valor = Integer.parseInt(numero.trim());
            return valor > 0 ? valor : -1;
        } catch (NumberFormatException e) {
            return -1;
        } catch (ArrayIndexOutOfBoundsException e) {
            return -1;
        }
    }

    private double validarHoras(String horasTexto) {
        try {
            double horas = Double.parseDouble(horasTexto.trim());
            if (horas > 0 && horas <= 168) {
                return horas;
            }
            return -1;
        } catch (NumberFormatException e) {
            return -1;
        } catch (NullPointerException e) {
            return -1;
        }
    }
}

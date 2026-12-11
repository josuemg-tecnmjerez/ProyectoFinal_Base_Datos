package com.example.controlador;

import com.example.dao.SubordinadoDAO;
import com.example.modelo.Subordinado;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SubordinadoControlador {

    private final SubordinadoDAO subordinadoDAO = new SubordinadoDAO();

    public String agregar(String dniEmpleado, String nombre,
                          String sexo, String fechaNac, String relacion) {
        String error = validarDatos(dniEmpleado, nombre, sexo, fechaNac, relacion);
        if (error != null) {
            return error;
        }

        try {
            subordinadoDAO.agregar(new Subordinado(
                    dniEmpleado.trim(), nombre.trim(), sexo,
                    fechaNac.trim(), relacion.trim()));
            return "OK";
        } catch (SQLException e) {
            return "No se pudo agregar el subordinado: " + e.getMessage();
        }
    }

    public String actualizar(String dniEmpleado, String nombre,
                             String sexo, String fechaNac, String relacion) {
        String error = validarDatos(dniEmpleado, nombre, sexo, fechaNac, relacion);
        if (error != null) {
            return error;
        }

        try {
            subordinadoDAO.actualizar(new Subordinado(
                    dniEmpleado.trim(), nombre.trim(), sexo,
                    fechaNac.trim(), relacion.trim()));
            return "OK";
        } catch (SQLException e) {
            return "No se pudo actualizar el subordinado: " + e.getMessage();
        }
    }

    public String eliminar(String dniEmpleado, String nombre) {
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Seleccione un empleado válido.";
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            return "Seleccione un subordinado válido.";
        }

        try {
            subordinadoDAO.eliminar(dniEmpleado.trim(), nombre.trim());
            return "OK";
        } catch (SQLException e) {
            return "No se pudo eliminar el subordinado: " + e.getMessage();
        }
    }

    private String validarDatos(String dniEmpleado, String nombre,
                                String sexo, String fechaNac, String relacion) {
        if (dniEmpleado == null || dniEmpleado.trim().isEmpty()) {
            return "Seleccione un empleado válido.";
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del subordinado es obligatorio.";
        }
        if (nombre.trim().length() > 20) {
            return "El nombre del subordinado no puede superar 20 caracteres.";
        }
        if (relacion == null || relacion.trim().isEmpty()) {
            return "La relación es obligatoria.";
        }
        if (relacion.trim().length() > 20) {
            return "La relación no puede superar 20 caracteres.";
        }
        if (!"M".equals(sexo) && !"F".equals(sexo)) {
            return "Seleccione el sexo M o F.";
        }
        if (fechaNac == null || fechaNac.trim().isEmpty()
                || !esFechaValida(fechaNac.trim())) {
            return "La fecha debe tener el formato AAAA-MM-DD y ser válida.";
        }
        return null;
    }

    private boolean esFechaValida(String fecha) {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        formato.setLenient(false);
        try {
            Date fechaConvertida = formato.parse(fecha);
            return formato.format(fechaConvertida).equals(fecha);
        } catch (ParseException e) {
            return false;
        }
    }
}

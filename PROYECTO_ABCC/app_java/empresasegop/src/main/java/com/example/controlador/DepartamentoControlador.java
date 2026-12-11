package com.example.controlador;

import com.example.dao.DepartamentoDAO;
import com.example.modelo.Departamento;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DepartamentoControlador {

    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();

    public String agregar(String numero, String nombre, String dniDirector,
                          String fechaIngreso) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "El número de departamento debe ser un entero positivo.";
        }

        // Las validaciones se hacen antes de enviar datos al DAO.
        String error = validarDatos(nombre, fechaIngreso);
        if (error != null) {
            return error;
        }

        Departamento departamento = crearDepartamento(
                numeroDpto, nombre, dniDirector, fechaIngreso);
        try {
            departamentoDAO.agregar(departamento);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo agregar el departamento: " + e.getMessage();
        }
    }

    public String actualizar(String numero, String nombre, String dniDirector,
                             String fechaIngreso) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "El número de departamento debe ser un entero positivo.";
        }

        String error = validarDatos(nombre, fechaIngreso);
        if (error != null) {
            return error;
        }

        Departamento departamento = crearDepartamento(
                numeroDpto, nombre, dniDirector, fechaIngreso);
        try {
            departamentoDAO.actualizar(departamento);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo actualizar el departamento: " + e.getMessage();
        }
    }

    public String eliminar(String numero) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "El número de departamento debe ser un entero positivo.";
        }

        try {
            departamentoDAO.eliminar(numeroDpto);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo eliminar el departamento: " + e.getMessage();
        }
    }

    private Departamento crearDepartamento(int numeroDpto, String nombre,
                                           String dniDirector, String fechaIngreso) {
        String nombreLimpio = nombre.trim();
        String dniLimpio = "Ninguno".equals(dniDirector) ? null : dniDirector;
        String fechaLimpia = fechaIngreso.trim();
        if (fechaLimpia.isEmpty()) {
            fechaLimpia = null;
        }
        return new Departamento(numeroDpto, nombreLimpio, dniLimpio, fechaLimpia);
    }

    private String validarDatos(String nombre, String fechaIngreso) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del departamento es obligatorio.";
        }
        if (nombre.trim().length() > 20) {
            return "El nombre del departamento no puede superar 20 caracteres.";
        }
        if (fechaIngreso != null && !fechaIngreso.trim().isEmpty()
                && !esFechaValida(fechaIngreso.trim())) {
            return "La fecha debe tener el formato AAAA-MM-DD y ser válida.";
        }
        return null;
    }

    private int validarNumero(String numero) {
        try {
            return Integer.parseInt(numero.trim());
        } catch (NumberFormatException e) {
            return -1;
        } catch (NullPointerException e) {
            return -1;
        }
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

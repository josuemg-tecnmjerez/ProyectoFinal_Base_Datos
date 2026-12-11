package com.example.controlador;

import com.example.dao.ProyectoDAO;
import com.example.modelo.Proyecto;
import java.sql.SQLException;

public class ProyectoControlador {

    private final ProyectoDAO proyectoDAO = new ProyectoDAO();

    public String agregar(String numProyecto, String nombreProyecto,
                          String ubicacionProyecto, String departamentoSeleccionado) {
        int numero = validarNumeroPositivo(numProyecto);
        if (numero < 1) {
            return "El número de proyecto debe ser un entero positivo.";
        }

        String error = validarDatos(nombreProyecto, ubicacionProyecto);
        if (error != null) {
            return error;
        }

        int numeroDpto = obtenerNumeroDepartamento(departamentoSeleccionado);
        if (numeroDpto < 1) {
            return "Seleccione un departamento válido.";
        }

        Proyecto proyecto = crearProyecto(
                numero, nombreProyecto, ubicacionProyecto, numeroDpto);
        try {
            proyectoDAO.agregar(proyecto);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo agregar el proyecto: " + e.getMessage();
        }
    }

    public String actualizar(String numProyecto, String nombreProyecto,
                             String ubicacionProyecto,
                             String departamentoSeleccionado) {
        int numero = validarNumeroPositivo(numProyecto);
        if (numero < 1) {
            return "El número de proyecto debe ser un entero positivo.";
        }

        String error = validarDatos(nombreProyecto, ubicacionProyecto);
        if (error != null) {
            return error;
        }

        int numeroDpto = obtenerNumeroDepartamento(departamentoSeleccionado);
        if (numeroDpto < 1) {
            return "Seleccione un departamento válido.";
        }

        Proyecto proyecto = crearProyecto(
                numero, nombreProyecto, ubicacionProyecto, numeroDpto);
        try {
            proyectoDAO.actualizar(proyecto);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo actualizar el proyecto: " + e.getMessage();
        }
    }

    public String eliminar(String numProyecto) {
        int numero = validarNumeroPositivo(numProyecto);
        if (numero < 1) {
            return "El número de proyecto debe ser un entero positivo.";
        }

        try {
            proyectoDAO.eliminar(numero);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo eliminar el proyecto: " + e.getMessage();
        }
    }

    private Proyecto crearProyecto(int numero, String nombre,
                                    String ubicacion, int numeroDpto) {
        String nombreLimpio = nombre.trim();
        String ubicacionLimpia = ubicacion == null
                ? null : ubicacion.trim();
        if (ubicacionLimpia != null && ubicacionLimpia.isEmpty()) {
            ubicacionLimpia = null;
        }
        return new Proyecto(
                numero, nombreLimpio, ubicacionLimpia, numeroDpto);
    }

    private String validarDatos(String nombre, String ubicacion) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del proyecto es obligatorio.";
        }
        if (nombre.trim().length() > 20) {
            return "El nombre del proyecto no puede superar 20 caracteres.";
        }
        if (ubicacion != null && !ubicacion.trim().isEmpty()
                && ubicacion.trim().length() > 20) {
            return "La ubicación no puede superar 20 caracteres.";
        }
        return null;
    }

    private int obtenerNumeroDepartamento(String departamentoSeleccionado) {
        if (departamentoSeleccionado == null
                || departamentoSeleccionado.trim().isEmpty()) {
            return -1;
        }

        try {
            String numero = departamentoSeleccionado.split(" - ", 2)[0];
            return validarNumeroPositivo(numero);
        } catch (ArrayIndexOutOfBoundsException e) {
            return -1;
        }
    }

    private int validarNumeroPositivo(String texto) {
        try {
            int numero = Integer.parseInt(texto.trim());
            return numero > 0 ? numero : -1;
        } catch (NumberFormatException e) {
            return -1;
        } catch (NullPointerException e) {
            return -1;
        }
    }
}

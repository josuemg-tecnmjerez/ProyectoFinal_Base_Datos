package com.example.controlador;

import com.example.dao.LocalizacionDptoDAO;
import com.example.modelo.LocalizacionDpto;
import java.sql.SQLException;

public class LocalizacionDptoControlador {

    private final LocalizacionDptoDAO localizacionDAO = new LocalizacionDptoDAO();

    public String agregar(String numero, String ubicacion) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "Seleccione un departamento válido.";
        }

        String error = validarUbicacion(ubicacion);
        if (error != null) {
            return error;
        }

        LocalizacionDpto localizacion =
                new LocalizacionDpto(numeroDpto, ubicacion.trim());
        try {
            localizacionDAO.agregar(localizacion);
            return "OK";
        } catch (SQLException e) {
            return "No se pudo agregar la ubicación: " + e.getMessage();
        }
    }

    public String actualizar(String numero, String ubicacionAnterior,
                             String ubicacionNueva) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "Seleccione un departamento válido.";
        }

        String error = validarUbicacion(ubicacionNueva);
        if (error != null) {
            return error;
        }
        if (ubicacionAnterior == null || ubicacionAnterior.trim().isEmpty()) {
            return "Seleccione una ubicación para actualizar.";
        }

        try {
            localizacionDAO.actualizar(
                    numeroDpto, ubicacionAnterior.trim(), ubicacionNueva.trim());
            return "OK";
        } catch (SQLException e) {
            return "No se pudo actualizar la ubicación: " + e.getMessage();
        }
    }

    public String eliminar(String numero, String ubicacion) {
        int numeroDpto = validarNumero(numero);
        if (numeroDpto < 1) {
            return "Seleccione un departamento válido.";
        }

        String error = validarUbicacion(ubicacion);
        if (error != null) {
            return error;
        }

        try {
            localizacionDAO.eliminar(numeroDpto, ubicacion.trim());
            return "OK";
        } catch (SQLException e) {
            return "No se pudo eliminar la ubicación: " + e.getMessage();
        }
    }

    private String validarUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            return "La ubicación es obligatoria.";
        }
        if (ubicacion.trim().length() > 20) {
            return "La ubicación no puede superar 20 caracteres.";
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
}

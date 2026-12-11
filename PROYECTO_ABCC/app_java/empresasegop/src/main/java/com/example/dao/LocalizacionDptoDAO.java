package com.example.dao;

import com.example.config.ConexionBD;
import com.example.modelo.LocalizacionDpto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LocalizacionDptoDAO {

    public void agregar(LocalizacionDpto localizacion) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "INSERT INTO LOCALIZACIONES_DPTO "
                + "(NumeroDpto, UbicacionDpto) VALUES (?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, localizacion.getNumeroDpto());
            sentencia.setString(2, localizacion.getUbicacionDpto());
            ejecutarActualizacion(sentencia);
        }
    }

    public void actualizar(int numeroDpto, String ubicacionAnterior,
                           String ubicacionNueva) throws SQLException {
        Connection conexion = obtenerConexion();
        // Se usan los dos campos de la llave compuesta en el WHERE.
        String sql = "UPDATE LOCALIZACIONES_DPTO SET UbicacionDpto=? "
                + "WHERE NumeroDpto=? AND UbicacionDpto=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, ubicacionNueva);
            sentencia.setInt(2, numeroDpto);
            sentencia.setString(3, ubicacionAnterior);
            ejecutarActualizacion(sentencia);
        }
    }

    public void eliminar(int numeroDpto, String ubicacionDpto) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "DELETE FROM LOCALIZACIONES_DPTO "
                + "WHERE NumeroDpto=? AND UbicacionDpto=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, numeroDpto);
            sentencia.setString(2, ubicacionDpto);
            ejecutarActualizacion(sentencia);
        }
    }

    private Connection obtenerConexion() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }
        return conexion;
    }

    private void ejecutarActualizacion(PreparedStatement sentencia) throws SQLException {
        int filas = sentencia.executeUpdate();
        if (filas == 0) {
            throw new SQLException("No se encontró la ubicación.");
        }
    }
}

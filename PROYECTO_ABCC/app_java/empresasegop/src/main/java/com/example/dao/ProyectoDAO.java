package com.example.dao;

import com.example.config.ConexionBD;
import com.example.modelo.Proyecto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProyectoDAO {

    private static final String CONSULTA_TODOS =
            "SELECT p.NumProyecto AS NUMERO, p.NombreProyecto AS PROYECTO, "
            + "p.UbicacionProyecto AS UBICACION, p.NumDptoProyecto AS NUM_DPTO, "
            + "d.NombreDpto AS DEPARTAMENTO "
            + "FROM PROYECTO p INNER JOIN DEPARTAMENTO d "
            + "ON p.NumDptoProyecto = d.NumeroDpto "
            + "ORDER BY p.NumProyecto";

    public void agregar(Proyecto proyecto) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "INSERT INTO PROYECTO "
                + "(NumProyecto, NombreProyecto, UbicacionProyecto, NumDptoProyecto) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, proyecto.getNumProyecto());
            sentencia.setString(2, proyecto.getNombreProyecto());
            establecerUbicacion(sentencia, 3, proyecto.getUbicacionProyecto());
            sentencia.setInt(4, proyecto.getNumDptoProyecto());
            ejecutarActualizacion(sentencia);
        }
    }

    public void actualizar(Proyecto proyecto) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "UPDATE PROYECTO SET NombreProyecto=?, "
                + "UbicacionProyecto=?, NumDptoProyecto=? "
                + "WHERE NumProyecto=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, proyecto.getNombreProyecto());
            establecerUbicacion(sentencia, 2, proyecto.getUbicacionProyecto());
            sentencia.setInt(3, proyecto.getNumDptoProyecto());
            sentencia.setInt(4, proyecto.getNumProyecto());
            ejecutarActualizacion(sentencia);
        }
    }

    public void eliminar(int numProyecto) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "DELETE FROM PROYECTO WHERE NumProyecto=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, numProyecto);
            ejecutarActualizacion(sentencia);
        }
    }

    public List<String> listarProyectosCombo() throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT NumProyecto, NombreProyecto "
                + "FROM PROYECTO ORDER BY NumProyecto";
        List<String> proyectos = new ArrayList<String>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                proyectos.add(resultados.getInt("NumProyecto") + " - "
                        + resultados.getString("NombreProyecto"));
            }
        }
        return proyectos;
    }

    public String obtenerConsultaTodos() {
        return CONSULTA_TODOS;
    }

    public String obtenerConsultaBusqueda(String criterio) {
        String texto = criterio.trim();
        String textoSeguro = texto.replace("'", "''");

        try {
            int numero = Integer.parseInt(texto);
            return "SELECT p.NumProyecto AS NUMERO, p.NombreProyecto AS PROYECTO, "
                    + "p.UbicacionProyecto AS UBICACION, "
                    + "p.NumDptoProyecto AS NUM_DPTO, d.NombreDpto AS DEPARTAMENTO "
                    + "FROM PROYECTO p INNER JOIN DEPARTAMENTO d "
                    + "ON p.NumDptoProyecto = d.NumeroDpto "
                    + "WHERE p.NumProyecto=" + numero
                    + " ORDER BY p.NumProyecto";
        } catch (NumberFormatException e) {
            return "SELECT p.NumProyecto AS NUMERO, p.NombreProyecto AS PROYECTO, "
                    + "p.UbicacionProyecto AS UBICACION, "
                    + "p.NumDptoProyecto AS NUM_DPTO, d.NombreDpto AS DEPARTAMENTO "
                    + "FROM PROYECTO p INNER JOIN DEPARTAMENTO d "
                    + "ON p.NumDptoProyecto = d.NumeroDpto "
                    + "WHERE UPPER(p.NombreProyecto) LIKE UPPER('%"
                    + textoSeguro + "%') "
                    + "OR UPPER(p.UbicacionProyecto) LIKE UPPER('%"
                    + textoSeguro + "%') "
                    + "ORDER BY p.NumProyecto";
        }
    }

    private Connection obtenerConexion() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }
        return conexion;
    }

    private void establecerUbicacion(PreparedStatement sentencia,
                                     int posicion, String ubicacion)
            throws SQLException {
        if (ubicacion == null) {
            sentencia.setNull(posicion, java.sql.Types.VARCHAR);
        } else {
            sentencia.setString(posicion, ubicacion);
        }
    }

    private void ejecutarActualizacion(PreparedStatement sentencia)
            throws SQLException {
        int filas = sentencia.executeUpdate();
        if (filas == 0) {
            throw new SQLException("No se encontró el proyecto.");
        }
    }
}

        package com.example.dao;

import com.example.config.ConexionBD;
import com.example.modelo.TrabajaEn;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrabajaEnDAO {

    private static final String CONSULTA_TODOS =
            "SELECT t.DniEmpleado AS DNI, "
            + "e.Nombre || ' ' || e.Apellido1 AS EMPLEADO, "
            + "t.NumProy AS NUM_PROY, p.NombreProyecto AS PROYECTO, "
            + "t.Horas AS HORAS "
            + "FROM TRABAJA_EN t "
            + "INNER JOIN EMPLEADO e ON t.DniEmpleado = e.Dni "
            + "INNER JOIN PROYECTO p ON t.NumProy = p.NumProyecto "
            + "ORDER BY t.DniEmpleado, t.NumProy";

    private static final String CONSULTA_VISTA =
            "SELECT * FROM vw_empleados_proyectos";

    public void agregar(TrabajaEn trabajaEn) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "INSERT INTO TRABAJA_EN (DniEmpleado, NumProy, Horas) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, trabajaEn.getDniEmpleado());
            sentencia.setInt(2, trabajaEn.getNumProy());
            sentencia.setDouble(3, trabajaEn.getHoras());
            ejecutarActualizacion(sentencia);
        }
    }

    public void actualizar(TrabajaEn trabajaEn) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "UPDATE TRABAJA_EN SET Horas=? "
                + "WHERE DniEmpleado=? AND NumProy=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setDouble(1, trabajaEn.getHoras());
            sentencia.setString(2, trabajaEn.getDniEmpleado());
            sentencia.setInt(3, trabajaEn.getNumProy());
            ejecutarActualizacion(sentencia);
        }
    }

    public void eliminar(String dniEmpleado, int numProy) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "DELETE FROM TRABAJA_EN "
                + "WHERE DniEmpleado=? AND NumProy=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, dniEmpleado);
            sentencia.setInt(2, numProy);
            ejecutarActualizacion(sentencia);
        }
    }

    public double obtenerTotalHorasEmpleado(String dni) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT fn_horas_empleado(?) FROM DUAL";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, dni);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (resultados.next()) {
                    return resultados.getDouble(1);
                }
            }
        }
        return 0;
    }

    public String obtenerConsultaTodos() {
        return CONSULTA_TODOS;
    }

    public String obtenerConsultaVista() {
        return CONSULTA_VISTA;
    }

    public String obtenerConsultaVistaFiltrada(String criterio) {
        String textoSeguro = criterio.trim().replace("'", "''");
        return "SELECT * FROM vw_empleados_proyectos "
                + "WHERE UPPER(EMPLEADO) LIKE UPPER('%" + textoSeguro + "%') "
                + "OR UPPER(PROYECTO) LIKE UPPER('%" + textoSeguro + "%') "
                + "OR UPPER(DEPARTAMENTO) LIKE UPPER('%" + textoSeguro + "%')";
    }

    private Connection obtenerConexion() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }
        return conexion;
    }

    private void ejecutarActualizacion(PreparedStatement sentencia)
            throws SQLException {
        int filas = sentencia.executeUpdate();
        if (filas == 0) {
            throw new SQLException("No se encontró la asignación.");
        }
    }
}

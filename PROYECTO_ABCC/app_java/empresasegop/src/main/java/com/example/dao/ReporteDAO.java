package com.example.dao;

import com.example.config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {

    private static final String CONSULTA_BITACORA =
            "SELECT id_log AS ID, dni_emp AS DNI, accion AS ACCION, "
            + "detalle AS DETALLE, "
            + "TO_CHAR(fecha, 'YYYY-MM-DD HH24:MI:SS') AS FECHA "
            + "FROM BITACORA_EMPLEADOS ORDER BY id_log DESC";

    public Map<String, Double> obtenerHorasPorProyecto() throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT p.NombreProyecto, NVL(SUM(t.Horas), 0) AS TotalHoras "
                + "FROM PROYECTO p LEFT JOIN TRABAJA_EN t "
                + "ON p.NumProyecto = t.NumProy "
                + "GROUP BY p.NombreProyecto "
                + "ORDER BY p.NombreProyecto";
        Map<String, Double> datos = new LinkedHashMap<String, Double>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                datos.put(resultados.getString("NombreProyecto"),
                        resultados.getDouble("TotalHoras"));
            }
        }
        return datos;
    }

    public Map<String, Integer> obtenerProyectosPorDepartamento()
            throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT d.NombreDpto, COUNT(p.NumProyecto) AS TotalProyectos "
                + "FROM DEPARTAMENTO d LEFT JOIN PROYECTO p "
                + "ON d.NumeroDpto = p.NumDptoProyecto "
                + "GROUP BY d.NombreDpto "
                + "ORDER BY d.NombreDpto";
        Map<String, Integer> datos = new LinkedHashMap<String, Integer>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                datos.put(resultados.getString("NombreDpto"),
                        resultados.getInt("TotalProyectos"));
            }
        }
        return datos;
    }

    public List<String[]> obtenerDatosVistaProyectos() throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT DNI, EMPLEADO, SUELDO, PROYECTO, "
                + "DEPARTAMENTO, HORAS FROM vw_empleados_proyectos "
                + "ORDER BY DEPARTAMENTO, EMPLEADO";
        List<String[]> filas = new ArrayList<String[]>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                filas.add(new String[] {
                    resultados.getString("DNI"),
                    resultados.getString("EMPLEADO"),
                    resultados.getString("SUELDO"),
                    resultados.getString("PROYECTO"),
                    resultados.getString("DEPARTAMENTO"),
                    resultados.getString("HORAS")
                });
            }
        }
        return filas;
    }

    public List<String[]> obtenerDatosBitacora() throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT id_log, dni_emp, accion, detalle, "
                + "TO_CHAR(fecha, 'YYYY-MM-DD HH24:MI:SS') "
                + "FROM BITACORA_EMPLEADOS ORDER BY id_log DESC";
        List<String[]> filas = new ArrayList<String[]>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                filas.add(new String[] {
                    resultados.getString("id_log"),
                    resultados.getString("dni_emp"),
                    resultados.getString("accion"),
                    resultados.getString("detalle"),
                    resultados.getString(5)
                });
            }
        }
        return filas;
    }

    public String obtenerConsultaBitacora() {
        return CONSULTA_BITACORA;
    }

    private Connection obtenerConexion() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }
        return conexion;
    }
}

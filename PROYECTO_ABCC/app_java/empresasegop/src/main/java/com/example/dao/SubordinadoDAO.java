package com.example.dao;

import com.example.config.ConexionBD;
import com.example.modelo.Subordinado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SubordinadoDAO {

    private static final String CONSULTA_TODOS =
            "SELECT DniEmpleado AS DNI_EMP, "
            + "NombSubordinado AS SUBORDINADO, Sexo, "
            + "TO_CHAR(FechaNac, 'YYYY-MM-DD') AS FECHA_NAC, "
            + "fn_calcular_edad(FechaNac) AS EDAD, Relacion "
            + "FROM SUBORDINADO "
            + "ORDER BY DniEmpleado, NombSubordinado";

    public void agregar(Subordinado subordinado) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "INSERT INTO SUBORDINADO "
                + "(DniEmpleado, NombSubordinado, Sexo, FechaNac, Relacion) "
                + "VALUES (?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, subordinado.getDniEmpleado());
            sentencia.setString(2, subordinado.getNombSubordinado());
            sentencia.setString(3, subordinado.getSexo());
            sentencia.setString(4, subordinado.getFechaNac());
            sentencia.setString(5, subordinado.getRelacion());
            ejecutarActualizacion(sentencia);
        }
    }

    public void actualizar(Subordinado subordinado) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "UPDATE SUBORDINADO SET Sexo=?, "
                + "FechaNac=TO_DATE(?, 'YYYY-MM-DD'), Relacion=? "
                + "WHERE DniEmpleado=? AND NombSubordinado=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, subordinado.getSexo());
            sentencia.setString(2, subordinado.getFechaNac());
            sentencia.setString(3, subordinado.getRelacion());
            sentencia.setString(4, subordinado.getDniEmpleado());
            sentencia.setString(5, subordinado.getNombSubordinado());
            ejecutarActualizacion(sentencia);
        }
    }

    public void eliminar(String dniEmpleado, String nombSubordinado)
            throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "DELETE FROM SUBORDINADO "
                + "WHERE DniEmpleado=? AND NombSubordinado=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, dniEmpleado);
            sentencia.setString(2, nombSubordinado);
            ejecutarActualizacion(sentencia);
        }
    }

    public String obtenerConsultaTodos() {
        return CONSULTA_TODOS;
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
            throw new SQLException("No se encontró el subordinado.");
        }
    }
}

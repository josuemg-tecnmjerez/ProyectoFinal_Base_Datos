package com.example.dao;

import com.example.config.ConexionBD;
import com.example.modelo.Departamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoDAO {

    public void agregar(Departamento departamento) throws SQLException {
        Connection conexion = obtenerConexion();
        String fecha = departamento.getFechaIngresoDirector();
        String sql;

        // Si no hay fecha, se guarda NULL; si existe, se usa TO_DATE.
        if (fecha == null) {
            sql = "INSERT INTO DEPARTAMENTO "
                    + "(NumeroDpto, NombreDpto, DniDirector, FechaIngresoDirector) "
                    + "VALUES (?, ?, ?, NULL)";
        } else {
            sql = "INSERT INTO DEPARTAMENTO "
                    + "(NumeroDpto, NombreDpto, DniDirector, FechaIngresoDirector) "
                    + "VALUES (?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'))";
        }

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, departamento.getNumeroDpto());
            sentencia.setString(2, departamento.getNombreDpto());
            establecerDniDirector(sentencia, 3, departamento.getDniDirector());
            if (fecha != null) {
                sentencia.setString(4, fecha);
            }
            ejecutarActualizacion(sentencia);
        }
    }

    public void actualizar(Departamento departamento) throws SQLException {
        Connection conexion = obtenerConexion();
        String fecha = departamento.getFechaIngresoDirector();
        String sql;

        // El UPDATE cambia la fecha a NULL o usa TO_DATE según el dato recibido.
        if (fecha == null) {
            sql = "UPDATE DEPARTAMENTO "
                    + "SET NombreDpto=?, DniDirector=?, FechaIngresoDirector=NULL "
                    + "WHERE NumeroDpto=?";
        } else {
            sql = "UPDATE DEPARTAMENTO "
                    + "SET NombreDpto=?, DniDirector=?, "
                    + "FechaIngresoDirector=TO_DATE(?, 'YYYY-MM-DD') "
                    + "WHERE NumeroDpto=?";
        }

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, departamento.getNombreDpto());
            establecerDniDirector(sentencia, 2, departamento.getDniDirector());
            if (fecha == null) {
                sentencia.setInt(3, departamento.getNumeroDpto());
            } else {
                sentencia.setString(3, fecha);
                sentencia.setInt(4, departamento.getNumeroDpto());
            }
            ejecutarActualizacion(sentencia);
        }
    }

    public void eliminar(int numeroDpto) throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "DELETE FROM DEPARTAMENTO WHERE NumeroDpto=?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, numeroDpto);
            ejecutarActualizacion(sentencia);
        }
    }

    public List<String> listarDepartamentosCombo() throws SQLException {
        Connection conexion = obtenerConexion();
        String sql = "SELECT NumeroDpto, NombreDpto FROM DEPARTAMENTO ORDER BY NumeroDpto";
        List<String> departamentos = new ArrayList<String>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                departamentos.add(resultados.getInt("NumeroDpto") + " - "
                        + resultados.getString("NombreDpto"));
            }
        }
        return departamentos;
    }

    private Connection obtenerConexion() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }
        return conexion;
    }

    private void establecerDniDirector(PreparedStatement sentencia,
                                       int posicion, String dniDirector)
            throws SQLException {
        if (dniDirector == null) {
            sentencia.setNull(posicion, java.sql.Types.VARCHAR);
        } else {
            sentencia.setString(posicion, dniDirector);
        }
    }

    private void ejecutarActualizacion(PreparedStatement sentencia) throws SQLException {
        int filas = sentencia.executeUpdate();
        if (filas == 0) {
            throw new SQLException("No se encontró el departamento.");
        }
    }
}

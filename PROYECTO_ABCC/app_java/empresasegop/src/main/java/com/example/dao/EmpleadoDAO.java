package com.example.dao;

import com.example.config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    public List<String> listarDniEmpleados() throws SQLException {
        Connection conexion = ConexionBD.getInstancia().getConexion();
        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }

        String sql = "SELECT Dni FROM EMPLEADO ORDER BY Dni";
        List<String> dniEmpleados = new ArrayList<String>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                dniEmpleados.add(resultados.getString("Dni"));
            }
        }
        return dniEmpleados;
    }
}

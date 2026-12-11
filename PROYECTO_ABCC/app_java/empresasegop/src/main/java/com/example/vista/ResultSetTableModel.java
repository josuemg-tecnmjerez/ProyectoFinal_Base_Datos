package com.empresa.empresasegop.vista;

import com.empresa.empresasegop.config.ConexionBD;
import java.sql.*;
import javax.swing.table.AbstractTableModel;

public class ResultSetTableModel extends AbstractTableModel {
    private Connection conexion;
    private Statement instruccion;
    private ResultSet conjuntoResultados;
    private ResultSetMetaData metaDatos;
    private int numeroDeFilas;
    private boolean conectadoALaBaseDeDatos = false;

    // Ahora usa la conexión Singleton de Oracle automáticamente
    public ResultSetTableModel(String consulta) throws SQLException {
        conexion = ConexionBD.getInstancia().getConexion();

        if (conexion == null) {
            throw new SQLException("No hay conexión activa con Oracle.");
        }

        instruccion = conexion.createStatement(
            ResultSet.TYPE_SCROLL_INSENSITIVE,
            ResultSet.CONCUR_READ_ONLY
        );

        conectadoALaBaseDeDatos = true;
        establecerConsulta(consulta);
    }

    @Override
    public Class<?> getColumnClass(int columna) throws IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");
        try {
            String nombreClase = metaDatos.getColumnClassName(columna + 1);
            return Class.forName(nombreClase);
        } catch (Exception e) {
            return Object.class;
        }
    }

    @Override
    public int getColumnCount() throws IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");
        try {
            return metaDatos.getColumnCount();
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public String getColumnName(int columna) throws IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");
        try {
            // getColumnLabel respeta los alias (AS) de tus Vistas SQL
            return metaDatos.getColumnLabel(columna + 1);
        } catch (SQLException e) {
            return "";
        }
    }

    @Override
    public int getRowCount() throws IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");
        return numeroDeFilas;
    }

    @Override
    public Object getValueAt(int fila, int columna) throws IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");
        try {
            conjuntoResultados.absolute(fila + 1);
            return conjuntoResultados.getObject(columna + 1);
        } catch (SQLException e) {
            return "";
        }
    }

    public void establecerConsulta(String consulta) throws SQLException, IllegalStateException {
        if (!conectadoALaBaseDeDatos)
            throw new IllegalStateException("No hay conexión a la base de datos");

        conjuntoResultados = instruccion.executeQuery(consulta);
        metaDatos = conjuntoResultados.getMetaData();
        conjuntoResultados.last();
        numeroDeFilas = conjuntoResultados.getRow();
        fireTableStructureChanged();
    }

    public void cerrarConsulta() {
        try {
            if (instruccion != null) instruccion.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conectadoALaBaseDeDatos = false;
        }
    }
}
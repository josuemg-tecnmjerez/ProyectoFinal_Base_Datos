package com.empresa.empresasegop.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// PATRÓN DE DISEÑO #1: SINGLETON
// Garantiza que toda la app use una sola instancia de conexión a Oracle.
public class ConexionBD {

    private static ConexionBD instancia;
    private Connection conexion;

    // ⚠️ AJUSTA ESTOS 3 DATOS CON LOS DE TU ORACLE SQL DEVELOPER
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USUARIO = "EMPRESAsegOp"; // Tu usuario específico (NO SYSTEM)
    private static final String PASSWORD = "tu_password"; // Tu contraseña de ese usuario

    private ConexionBD() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("¡Conexión EXITOSA a Oracle SQL!");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver de Oracle. " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar con Oracle: " + e.getMessage());
        }
    }

    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexion;
    }
}
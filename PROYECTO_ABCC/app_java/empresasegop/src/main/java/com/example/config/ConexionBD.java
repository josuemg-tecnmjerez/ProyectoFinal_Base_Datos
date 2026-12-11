package com.example.config;

import java.sql.Connection;//gestion drivers
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
   
    private static ConexionBD instancia;
    private Connection conexion;

    private static final String URL= "jdbc:oracle:thin:@localhost:1521/FREEPDB1";
    private static final String USUARIO = "EMPRESAsegOp"
    private static final String PASSWORD = "15DEDICIEMBRE";

    private ConexionBD(){
        try{
            class.forName("oracle.jdbc.OracleDriver");
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexion exitosa");

        }catch(ClassNotFoundException e){
            System.err.println("Error: No se encontro el driver de Oracle" + e.getMessage());

        }catch(SQLException e){
            System.err.println("Error al conectar con Oracle" + e.getMessage());
        }

    }
    public static ConexionBD getInstancia() {
        if(instancia == null) {
            instancia = new ConexionBD();

        }
        return instancia;

    }
    public Connection getConexion() {
        return conexion;
    }

}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinal;
import java.sql.*;

/**
 *
 * @author josue
 */
public class Conection {
    static String url="jdbc:mysql://localhost:3306/BD_TallerBD_2026";
    static String user="JOSUEMIRAMONTES";
    static String pass="Mysql1234!";
    
    public static Connection Conectar()
    {
        Connection con=null;
        try
       {
        con=DriverManager.getConnection(url, user, pass);
            System.out.println("Conexion exitosa");
       }catch(SQLException e)
       {
           e.printStackTrace();
       }
        return con;
   
    
    
    }}
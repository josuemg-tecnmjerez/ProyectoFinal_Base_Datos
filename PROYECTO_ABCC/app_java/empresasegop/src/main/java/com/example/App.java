package com.empresa.empresasegop;

import com.empresa.empresasegop.config.ConexionBD;

public class App {
    public static void main(String[] args) {
        ConexionBD.getInstancia();
    }
}

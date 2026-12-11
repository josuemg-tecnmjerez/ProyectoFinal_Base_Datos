package com.example;

import com.example.vista.LoginFrame;
import com.example.vista.EstilosUI;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                EstilosUI.aplicarTemaGlobal();
                new LoginFrame().setVisible(true);
            }
        });
    }
}

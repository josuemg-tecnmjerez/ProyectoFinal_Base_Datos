package com.example.modelo;

public class LocalizacionDpto {

    private int numeroDpto;
    private String ubicacionDpto;

    public LocalizacionDpto(int numeroDpto, String ubicacionDpto) {
        this.numeroDpto = numeroDpto;
        this.ubicacionDpto = ubicacionDpto;
    }

    public int getNumeroDpto() {
        return numeroDpto;
    }

    public void setNumeroDpto(int numeroDpto) {
        this.numeroDpto = numeroDpto;
    }

    public String getUbicacionDpto() {
        return ubicacionDpto;
    }

    public void setUbicacionDpto(String ubicacionDpto) {
        this.ubicacionDpto = ubicacionDpto;
    }
}

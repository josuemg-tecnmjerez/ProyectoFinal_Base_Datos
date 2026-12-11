package com.example.modelo;

public class TrabajaEn {

    private String dniEmpleado;
    private int numProy;
    private double horas;

    public TrabajaEn(String dniEmpleado, int numProy, double horas) {
        this.dniEmpleado = dniEmpleado;
        this.numProy = numProy;
        this.horas = horas;
    }

    public String getDniEmpleado() {
        return dniEmpleado;
    }

    public void setDniEmpleado(String dniEmpleado) {
        this.dniEmpleado = dniEmpleado;
    }

    public int getNumProy() {
        return numProy;
    }

    public void setNumProy(int numProy) {
        this.numProy = numProy;
    }

    public double getHoras() {
        return horas;
    }

    public void setHoras(double horas) {
        this.horas = horas;
    }
}

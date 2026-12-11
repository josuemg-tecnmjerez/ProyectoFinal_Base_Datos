package com.example.modelo;

public class Departamento {

    private int numeroDpto;
    private String nombreDpto;
    private String dniDirector;
    private String fechaIngresoDirector;

    public Departamento(int numeroDpto, String nombreDpto,
                        String dniDirector, String fechaIngresoDirector) {
        this.numeroDpto = numeroDpto;
        this.nombreDpto = nombreDpto;
        this.dniDirector = dniDirector;
        this.fechaIngresoDirector = fechaIngresoDirector;
    }

    public int getNumeroDpto() {
        return numeroDpto;
    }

    public void setNumeroDpto(int numeroDpto) {
        this.numeroDpto = numeroDpto;
    }

    public String getNombreDpto() {
        return nombreDpto;
    }

    public void setNombreDpto(String nombreDpto) {
        this.nombreDpto = nombreDpto;
    }

    public String getDniDirector() {
        return dniDirector;
    }

    public void setDniDirector(String dniDirector) {
        this.dniDirector = dniDirector;
    }

    public String getFechaIngresoDirector() {
        return fechaIngresoDirector;
    }

    public void setFechaIngresoDirector(String fechaIngresoDirector) {
        this.fechaIngresoDirector = fechaIngresoDirector;
    }
}

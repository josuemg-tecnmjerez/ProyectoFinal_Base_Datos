package com.example.modelo;

public class Subordinado {

    private String dniEmpleado;
    private String nombSubordinado;
    private String sexo;
    private String fechaNac;
    private String relacion;

    public Subordinado(String dniEmpleado, String nombSubordinado,
                       String sexo, String fechaNac, String relacion) {
        this.dniEmpleado = dniEmpleado;
        this.nombSubordinado = nombSubordinado;
        this.sexo = sexo;
        this.fechaNac = fechaNac;
        this.relacion = relacion;
    }

    public String getDniEmpleado() {
        return dniEmpleado;
    }

    public void setDniEmpleado(String dniEmpleado) {
        this.dniEmpleado = dniEmpleado;
    }

    public String getNombSubordinado() {
        return nombSubordinado;
    }

    public void setNombSubordinado(String nombSubordinado) {
        this.nombSubordinado = nombSubordinado;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getFechaNac() {
        return fechaNac;
    }

    public void setFechaNac(String fechaNac) {
        this.fechaNac = fechaNac;
    }

    public String getRelacion() {
        return relacion;
    }

    public void setRelacion(String relacion) {
        this.relacion = relacion;
    }
}

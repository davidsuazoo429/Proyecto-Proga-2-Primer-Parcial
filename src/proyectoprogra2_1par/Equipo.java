/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoprogra2_1par;

/**
 *
 * @author David Suazo Palao
 */

public class Equipo {
    private String nombre;
    private String color;

    public Equipo(String nombre, String color) {
        this.nombre = nombre;
        this.color = color;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColor() {
        return color;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Equipo otro = (Equipo) obj;
        return nombre != null && nombre.equalsIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return nombre + " (" + color + ")";
    }
}

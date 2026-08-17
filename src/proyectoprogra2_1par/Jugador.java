/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoprogra2_1par;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author David Suazo Palao
 */
public class Jugador {
    private String username;
    private String password;
    private int puntos;
    private Date fechaIngreso;
    private boolean activo;
    private List<String> historial; 

    public Jugador(String username, String password) {
        this.username = username;
        this.password = password;
        this.puntos = 0;
        this.fechaIngreso = new Date();
        this.activo = true;
        this.historial = new ArrayList<>();
    }

    public String getUsername() { 
        return username; 
    }
    
    public String getPassword() { 
        return password; 
    }
    
    public void setPassword(String password) { 
        this.password = password;
    }
    
    public int getPuntos() { 
        return puntos; 
    }
    
    public void agregarPuntos(int pts) { 
        this.puntos += pts; 
    }

    public void sumarPuntos(int pts) { 
        this.puntos += pts; 
    }

    public Date getFechaIngreso() { 
        return fechaIngreso; 
    }
    
    public boolean isActivo() { 
        return activo; 
    }
    
    public void setActivo(boolean activo) { 
        this.activo = activo; 
    }

    public void agregarHistorial(String registro) {
        this.historial.add(registro);
    }

    public List<String> getHistorial() {
        return historial;
    }
}

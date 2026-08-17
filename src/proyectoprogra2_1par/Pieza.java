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
public abstract class Pieza {

    protected Equipo equipo;
    protected int ataque;
    protected int vida;
    protected int vidaMaxima;
    protected int escudo;
    protected int fila;
    protected int columna;

    public Pieza(Equipo equipo, int ataque, int vida, int escudo, int fila, int columna) {
        this.equipo = equipo;
        this.ataque = ataque;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.escudo = escudo;
        this.fila = fila;
        this.columna = columna;
    }

    public abstract TipoPieza getTipo();

    public abstract boolean esMovimientoValido(int filaDestino, int columnaDestino);

    // Ataque estándar: 1 casilla (usado por Vampiro, Necromante y Zombie)
    public boolean esAtaqueValido(int filaDestino, int columnaDestino) {
        int difFila = Math.abs(filaDestino - this.fila);
        int difCol = Math.abs(columnaDestino - this.columna);
        return (difFila <= 1 && difCol <= 1) && !(difFila == 0 && difCol == 0);
    }

    public void recibirDano(int puntosDano, boolean ignoraEscudo) {
        if (ignoraEscudo) {
            this.vida = this.vida - puntosDano;
        } else {
            if (this.escudo >= puntosDano) {
                this.escudo = this.escudo - puntosDano;
            } else {
                int sobrante = puntosDano - this.escudo;
                this.escudo = 0;
                this.vida = this.vida - sobrante;
            }
        }

        if (this.vida < 0) {
            this.vida = 0;
        }
    }

    public void curar(int cantidad) {
        this.vida = this.vida + cantidad;
        if (this.vida > this.vidaMaxima) {
            this.vidaMaxima = this.vida;
        }
    }

    public void morir() {
        this.vida = 0;
    }

    public boolean estaViva() {
        return this.vida > 0;
    }

    public Equipo getEquipo() { 
        return equipo; 
    }
    public int getAtaque() { 
        return ataque; 
    }
    public int getVida() { 
        return vida; 
    }
    public int getVidaMaxima() { 
        return vidaMaxima; 
    }
    public int getEscudo() { 
        return escudo; 
    }
    public int getFila() { 
        return fila; 
    }
    public int getColumna() { 
        return columna; 
    }

    public void setPosicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }
}
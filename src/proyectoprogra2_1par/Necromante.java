/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoprogra2_1par;

import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author David Suazo Palao
 */
public class Necromante extends Pieza {

    private List<Zombie> zombiesInvocados;

    public Necromante(Equipo equipo, int fila, int columna) {
        // Ataque: 4, Vida: 3, Escudo: 1
        super(equipo, 4, 3, 1, fila, columna);
        this.zombiesInvocados = new ArrayList<>();
    }

    @Override
    public TipoPieza getTipo() {
        return TipoPieza.MUERTE;
    }

    @Override
    public boolean esMovimientoValido(int destinoFila, int destinoColumna) {
        int dF = Math.abs(destinoFila - this.fila);
        int dC = Math.abs(destinoColumna - this.columna);
        return (dF <= 1 && dC <= 1) && !(dF == 0 && dC == 0);
    }

    public void agregarZombieControlado(Zombie z) {
        zombiesInvocados.add(z);
    }

    public List<Zombie> getZombiesInvocados() {
        return zombiesInvocados;
    }

    @Override
    public void morir() {
        super.morir();
        for (Zombie z : zombiesInvocados) {
            if (z != null) {
                z.morir();
            }
        }
        zombiesInvocados.clear();
    }
}

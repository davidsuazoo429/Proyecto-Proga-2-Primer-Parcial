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
public class Zombie extends Pieza {

    public Zombie(Equipo equipo, int fila, int columna) {
        // Ataque: 1, Vida: 1, Escudo: 0
        super(equipo, 1, 1, 0, fila, columna);
    }

    @Override
    public TipoPieza getTipo() {
        return TipoPieza.ZOMBIE;
    }

    @Override
    public boolean esMovimientoValido(int destinoFila, int destinoColumna) {
        return false;
    }
}

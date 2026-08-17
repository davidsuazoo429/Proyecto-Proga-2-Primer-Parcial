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
public class Vampiro extends Pieza {

    public Vampiro(Equipo equipo, int fila, int columna) {
        // Ataque: 3, Vida: 4, Escudo: 5
        super(equipo, 3, 4, 5, fila, columna);
    }

    @Override
    public TipoPieza getTipo() {
        return TipoPieza.VAMPIRO;
    }

    @Override
    public boolean esMovimientoValido(int destinoFila, int destinoColumna) {
        int dF = Math.abs(destinoFila - this.fila);
        int dC = Math.abs(destinoColumna - this.columna);
        return (dF <= 1 && dC <= 1) && !(dF == 0 && dC == 0);
    }
}



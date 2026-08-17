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
public class HombreLobo extends Pieza {

    public HombreLobo(Equipo equipo, int fila, int columna) {
        // Ataque: 5, Vida: 5, Escudo: 2
        super(equipo, 5, 5, 2, fila, columna);
    }

    @Override
    public TipoPieza getTipo() {
        return TipoPieza.HOMBRE_LOBO;
    }

    @Override
    public boolean esMovimientoValido(int destinoFila, int destinoColumna) {
        int dF = Math.abs(destinoFila - this.fila);
        int dC = Math.abs(destinoColumna - this.columna);
        return (dF <= 2 && dC <= 2) && !(dF == 0 && dC == 0);
    }

    @Override
    public boolean esAtaqueValido(int destinoFila, int destinoColumna) {
        return esMovimientoValido(destinoFila, destinoColumna);
    }
}

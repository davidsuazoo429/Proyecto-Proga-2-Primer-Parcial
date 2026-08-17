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
public class ControlPiezas {
    public static int contarPiezasActivas( Pieza[][] tablero, Equipo equipo, int f, int c){
        int proxFila;
        int proxColumna;
        if (f >= 6) {
            return 0;
        }
        if (c == 5) {
            proxFila = f + 1;  
            proxColumna = 0;  
        } else {
            proxFila = f;      
            proxColumna = c + 1; 
        }

        int conteoActual = 0;
        Pieza p = tablero[f][c];

        if (p != null && p.getEquipo().equals(equipo) && p.estaViva()) {
            conteoActual = 1;
        }

        return conteoActual + contarPiezasActivas(tablero, equipo, proxFila, proxColumna);
    }
    public static boolean tieneZombieAdyacenteRecursivo(Pieza[][] tablero, Equipo equipo, int f, int c, int dirIndex) {
        int[] dF = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dC = {-1, 0, 1, -1, 1, -1, 0, 1};

        if (dirIndex >= 8) return false;

        int nF = f + dF[dirIndex];
        int nC = c + dC[dirIndex];

        if (nF >= 0 && nF < 6 && nC >= 0 && nC < 6) {
            Pieza p = tablero[nF][nC];
            if (p instanceof Zombie && p.getEquipo().equals(equipo) && p.estaViva()) {
                return true;
            }
        }

        return tieneZombieAdyacenteRecursivo(tablero, equipo, f, c, dirIndex + 1);
    }
    
}

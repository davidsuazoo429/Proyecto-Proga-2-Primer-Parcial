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
public class TipoPieza {
    public static final TipoPieza HOMBRE_LOBO=new TipoPieza("Hombre Lobo");
    public static final TipoPieza VAMPIRO=new TipoPieza("Vampiro");
    public static final TipoPieza MUERTE=new TipoPieza("Muerte");
    public static final TipoPieza ZOMBIE=new TipoPieza("Zombie");
    
    private final String nombre;
    
    private TipoPieza(String nombre){
        this.nombre=nombre;
    }
    public String getNombre(){
        return nombre;
    }
    @Override
    public String toString(){
        return nombre;
    }
}

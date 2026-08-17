
package proyectoprogra2_1par;

import javax.swing.SwingUtilities;
/**
 *
 * @author David Suazo Palao
 */
public class Proyectoprogra2_1par {


    public static void main(String[] args) {
        // TODO code application logic here
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaLogin login = new VentanaLogin();
                login.setVisible(true);
            }
        });
    }
    
}

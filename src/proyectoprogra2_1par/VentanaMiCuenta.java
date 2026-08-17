/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoprogra2_1par;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
/**
 *
 * @author David Suazo Palao
 */
public class VentanaMiCuenta extends JDialog {

    private final Color COLOR_FONDO = new Color(18, 15, 20);
    private final Color COLOR_PANEL = new Color(30, 25, 35);
    private final Color COLOR_DORADO = new Color(212, 175, 55);
    private final Color COLOR_ROJO = new Color(90, 15, 20);
    private final Color COLOR_TEXTO = new Color(220, 220, 220);

    public VentanaMiCuenta(JFrame parent) {
        super(parent, "Mi Cuenta - Vampire Wargame", true);
        setSize(420, 480);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel panelContenedor = new JPanel(new GridBagLayout());
        panelContenedor.setBackground(COLOR_FONDO);

        JPanel cardCuenta = new JPanel();
        cardCuenta.setLayout(new BoxLayout(cardCuenta, BoxLayout.Y_AXIS));
        cardCuenta.setBackground(COLOR_PANEL);
        cardCuenta.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_DORADO, 2, true),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        cardCuenta.setPreferredSize(new Dimension(360, 400));

        Jugador u = GestorUsuarios.getUsuarioLogueado();

        JLabel lblTitulo = new JLabel("PERFIL DE JUGADOR");
        lblTitulo.setFont(new Font("Cinzel", Font.BOLD, 20));
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUser = new JLabel("Usuario: " + (u != null ? u.getUsername() : "N/A"));
        lblUser.setFont(new Font("Serif", Font.BOLD, 15));
        lblUser.setForeground(COLOR_TEXTO);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPuntos = new JLabel("Puntuación Total: " + (u != null ? u.getPuntos() : 0) + " pts");
        lblPuntos.setFont(new Font("Serif", Font.BOLD, 14));
        lblPuntos.setForeground(COLOR_DORADO);
        lblPuntos.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblFecha = new JLabel("Miembro desde: " + (u != null ? u.getFechaIngreso().toString() : "N/A"));
        lblFecha.setFont(new Font("Serif", Font.ITALIC, 11));
        lblFecha.setForeground(new Color(150, 140, 130));
        lblFecha.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnCambiarPass = crearBotonGotico("Cambiar Contraseña", new Color(40, 40, 50));
        JButton btnDesactivar = crearBotonGotico("Desactivar Cuenta", COLOR_ROJO);
        JButton btnVolver = crearBotonGotico("Volver al Menú", new Color(25, 25, 30));

        cardCuenta.add(lblTitulo);
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 15)));
        cardCuenta.add(lblUser);
        cardCuenta.add(lblPuntos);
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 5)));
        cardCuenta.add(lblFecha);
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 20)));
        cardCuenta.add(new JSeparator());
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 20)));
        cardCuenta.add(btnCambiarPass);
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 10)));
        cardCuenta.add(btnDesactivar);
        cardCuenta.add(Box.createRigidArea(new Dimension(0, 10)));
        cardCuenta.add(btnVolver);

        panelContenedor.add(cardCuenta);
        add(panelContenedor);

        btnCambiarPass.addActionListener(e -> cambiarPassword(u));
        btnDesactivar.addActionListener(e -> desactivarCuenta(u, parent));
        btnVolver.addActionListener(e -> this.dispose());
    }

    private JButton crearBotonGotico(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(280, 38));
        btn.setPreferredSize(new Dimension(280, 38));
        btn.setFont(new Font("Serif", Font.BOLD, 13));
        btn.setForeground(COLOR_DORADO);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void cambiarPassword(Jugador u) {
        if (u == null) return;
        String nuevaPass = JOptionPane.showInputDialog(this, "Ingrese nueva contraseña (exactamente 5 caracteres):");
        if (nuevaPass != null) {
            if (nuevaPass.length() == 5) {
                u.setPassword(nuevaPass);
                JOptionPane.showMessageDialog(this, "Contraseña actualizada exitosamente.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: La contraseña DEBE contener exactamente 5 caracteres.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void desactivarCuenta(Jugador u, JFrame parent) {
        if (u == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro que desea desactivar su cuenta?", "Confirmar Desactivacion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            u.setActivo(false);
            JOptionPane.showMessageDialog(this, "Su cuenta ha sido desactivada.");
            GestorUsuarios.cerrarSesion();
            this.dispose();
            if (parent != null) parent.dispose();
            new VentanaLogin().setVisible(true); 
        }
    }
}
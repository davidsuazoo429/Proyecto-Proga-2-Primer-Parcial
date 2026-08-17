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
public class VentanaReportes extends JDialog {

    private final Color COLOR_FONDO = new Color(18, 15, 20);
    private final Color COLOR_DORADO = new Color(212, 175, 55);
    private final Color COLOR_TEXTO = new Color(220, 220, 220);

    public VentanaReportes(JFrame parent) {
        super(parent, "Reportes del Juego", true);
        setSize(550, 450);
        setLocationRelativeTo(parent);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(COLOR_FONDO);
        pestanas.setForeground(COLOR_DORADO);

        JTextArea txtRanking = crearTextAreaGotico();
        Jugador[] ranking = GestorUsuarios.getRanking();
        StringBuilder sbRank = new StringBuilder("=== RANKING GENERAL DE JUGADORES ===\n\n");
        for (int i = 0; i < ranking.length; i++) {
            sbRank.append(" ").append(i + 1).append(". ")
                  .append(ranking[i].getUsername())
                  .append(" — ").append(ranking[i].getPuntos()).append(" Pts\n");
        }
        txtRanking.setText(sbRank.toString());
        pestanas.addTab("Ranking de Jugadores", crearScrollPane(txtRanking));

        JTextArea txtHistorial = crearTextAreaGotico();
        Jugador actual = GestorUsuarios.getUsuarioLogueado();
        String[] logs = GestorUsuarios.getHistorialUsuario(actual != null ? actual.getUsername() : "");
        StringBuilder sbHist = new StringBuilder("=== MI HISTORIAL DE BATAILLAS ===\n\n");
        for (String log : logs) {
            sbHist.append(" • ").append(log).append("\n");
        }
        txtHistorial.setText(sbHist.toString());
        pestanas.addTab("Mi Historial", crearScrollPane(txtHistorial));

        add(pestanas);
    }

    private JTextArea crearTextAreaGotico() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setBackground(new Color(25, 20, 28));
        area.setForeground(COLOR_TEXTO);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setMargin(new Insets(15, 15, 15, 15));
        return area;
    }

    private JScrollPane crearScrollPane(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        return scroll;
    }
}
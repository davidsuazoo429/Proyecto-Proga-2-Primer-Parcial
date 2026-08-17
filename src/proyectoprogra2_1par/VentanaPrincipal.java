package proyectoprogra2_1par;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
/**
 *
 * @author David Suazo Palao
 */
public class VentanaPrincipal extends JFrame {

    private JLabel lblTurno;
    private JLabel lblRuletaResultado;
    private JLabel lblPiezaSeleccionada;

    private Ruleta ruletaComponente; 
    private JButton btnRendirse;
    private JButton btnVerInformacion;

    private Tablero tablero;

    private JLabel lblPerdidasDoradas;
    private JLabel lblPerdidasOscuras;
    private JTextArea txtAvisos;

    private String nombreJugador1;
    private String nombreJugador2;

    // Paleta de colores
    private final Color COLOR_FONDO = new Color(18, 15, 20);
    private final Color COLOR_PANEL = new Color(30, 25, 35);
    private final Color COLOR_PANEL_CLARO = new Color(40, 34, 45);

    private final Color COLOR_DORADO = new Color(212, 175, 55);
    private final Color COLOR_DORADO_CLARO = new Color(235, 205, 100);

    private final Color COLOR_ROJO = new Color(220, 50, 50); 
    private final Color COLOR_ROJO_BOTON = new Color(120, 20, 25);

    private final Color COLOR_TEXTO = new Color(225, 225, 225);

    public VentanaPrincipal(String nombreJ1, String nombreJ2) {
        this.nombreJugador1 = (nombreJ1 != null && !nombreJ1.trim().isEmpty()) ? nombreJ1 : "Jugador 1";
        this.nombreJugador2 = (nombreJ2 != null && !nombreJ2.trim().isEmpty()) ? nombreJ2 : "Jugador 2";
        inicializarVentana();
    }

    public VentanaPrincipal() {
        Jugador actual = GestorUsuarios.getUsuarioLogueado();
        this.nombreJugador1 = (actual != null) ? actual.getUsername() : "Jugador 1";
        this.nombreJugador2 = "Jugador 2";
        inicializarVentana();
    }

    private void inicializarVentana() {
        setTitle("Vampire Wargame - Batalla Tactica");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setMinimumSize(new Dimension(1250, 780));
        setSize(1450, 850);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(COLOR_FONDO);

        JPanel panelSuperior = crearPanelSuperior();

        tablero = new Tablero();
        tablero.setOnAviso(this::agregarAviso);

        tablero.setOnVictoria(equipoGanador -> {
            actualizarPiezasPerdidas();

            boolean ganaronDoradas = equipoGanador.equalsIgnoreCase("Doradas");
            String usernameGanador = ganaronDoradas ? nombreJugador1 : nombreJugador2;
            String textoGanador = ganaronDoradas ? nombreJugador1 + " (DORADAS)" : nombreJugador2 + " (ROJAS)";

            int doradasTomadas = tablero.getDoradasTomadas();
            int rojasTomadas = tablero.getRojasTomadas();

            GestorUsuarios.registrarResultadoBatalla(nombreJugador1, nombreJugador2, doradasTomadas, rojasTomadas, usernameGanador);

            JOptionPane.showMessageDialog(
                    this,
                    "⚔️ ¡FIN DE LA BATALLA! ⚔️\n\n" +
                    "¡El jugador " + textoGanador + " ha ganado la partida!\n" +
                    "Marcador de piezas tomadas: " + doradasTomadas + " - " + rojasTomadas + "\n" +
                    "(+3 Puntos para " + usernameGanador + ")",
                    "Victoria Total",
                    JOptionPane.INFORMATION_MESSAGE
            );

            new MenuPrincipal().setVisible(true);
            this.dispose();
        });

        tablero.setOnCambioTurno(() -> {
            actualizarPanelTurno();
            if (ruletaComponente != null) {
                ruletaComponente.resetearSeleccion();
            }
            lblRuletaResultado.setText("Esperando giro...");
            lblPiezaSeleccionada.setText("Ninguna");
            agregarAviso("El turno ha cambiado.");
        });

        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setBackground(COLOR_FONDO);

        GridBagConstraints gbcTablero = new GridBagConstraints();
        gbcTablero.gridx = 0;
        gbcTablero.gridy = 0;
        gbcTablero.weightx = 1;
        gbcTablero.weighty = 1;
        gbcTablero.fill = GridBagConstraints.BOTH;
        gbcTablero.insets = new Insets(10, 10, 10, 10);
        panelCentro.add(tablero, gbcTablero);

        JPanel panelIzquierdo = crearPanelIzquierdo(); 
        JPanel panelDerecho = crearPanelDerecho();     

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(panelIzquierdo, BorderLayout.WEST);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);
        panelPrincipal.add(panelDerecho, BorderLayout.EAST);

        add(panelPrincipal);

        btnVerInformacion.addActionListener(e -> mostrarInformacionPieza());
        btnRendirse.addActionListener(e -> solicitarRendicion());

        actualizarPanelTurno();
        revalidate();
        repaint();
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_DORADO, 1),
                        new EmptyBorder(12, 20, 12, 20)
                )
        );

        JPanel panelJugadores = new JPanel(new GridLayout(1, 3, 15, 0));
        panelJugadores.setBackground(COLOR_FONDO);

        JLabel lblJ1 = new JLabel(nombreJugador1, SwingConstants.CENTER);
        lblJ1.setFont(new Font("Serif", Font.BOLD, 16));
        lblJ1.setForeground(COLOR_DORADO);

        JLabel vs = new JLabel("VS", SwingConstants.CENTER);
        vs.setFont(new Font("Serif", Font.BOLD, 18));
        vs.setForeground(COLOR_TEXTO);

        JLabel lblJ2 = new JLabel(nombreJugador2, SwingConstants.CENTER);
        lblJ2.setFont(new Font("Serif", Font.BOLD, 16));
        lblJ2.setForeground(COLOR_ROJO);

        panelJugadores.add(lblJ1);
        panelJugadores.add(vs);
        panelJugadores.add(lblJ2);

        lblTurno = new JLabel("TURNO: " + nombreJugador1.toUpperCase() + " • DORADAS", SwingConstants.CENTER);
        lblTurno.setFont(new Font("Serif", Font.BOLD, 20));
        lblTurno.setForeground(COLOR_DORADO);

        btnRendirse = crearBotonGotico("RENDIRSE", COLOR_ROJO_BOTON);

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBoton.setBackground(COLOR_FONDO);
        panelBoton.add(btnRendirse);

        panel.add(panelJugadores, BorderLayout.WEST);
        panel.add(lblTurno, BorderLayout.CENTER);
        panel.add(panelBoton, BorderLayout.EAST);

        return panel;
    }

    private JPanel crearPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_DORADO, 1),
                        new EmptyBorder(15, 12, 15, 12)
                )
        );
        panel.setPreferredSize(new Dimension(280, 0));

        JPanel panelPiezasPerdidas = crearPanelEstilizado();
        JLabel tituloPerdidas = crearTitulo("PIEZAS TOMADAS");
        lblPerdidasDoradas = crearLabelNormal("DORADAS TOMADAS: 0");
        lblPerdidasOscuras = crearLabelNormal("ROJAS TOMADAS: 0");

        panelPiezasPerdidas.add(tituloPerdidas);
        panelPiezasPerdidas.add(Box.createRigidArea(new Dimension(0, 8)));
        panelPiezasPerdidas.add(lblPerdidasDoradas);
        panelPiezasPerdidas.add(Box.createRigidArea(new Dimension(0, 5)));
        panelPiezasPerdidas.add(lblPerdidasOscuras);

        panel.add(panelPiezasPerdidas);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel panelAvisos = crearPanelEstilizado();
        JLabel tituloAvisos = crearTitulo("AVISOS DE LA PARTIDA");

        txtAvisos = new JTextArea();
        txtAvisos.setEditable(false);
        txtAvisos.setLineWrap(true);
        txtAvisos.setWrapStyleWord(true);
        txtAvisos.setBackground(new Color(20, 17, 23));
        txtAvisos.setForeground(COLOR_TEXTO);
        txtAvisos.setFont(new Font("Serif", Font.PLAIN, 12));
        txtAvisos.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scrollAvisos = new JScrollPane(txtAvisos);
        scrollAvisos.setPreferredSize(new Dimension(240, 220));
        scrollAvisos.setMaximumSize(new Dimension(240, 250));
        scrollAvisos.setBorder(new LineBorder(new Color(80, 70, 60), 1));

        panelAvisos.add(tituloAvisos);
        panelAvisos.add(Box.createRigidArea(new Dimension(0, 8)));
        panelAvisos.add(scrollAvisos);

        panel.add(panelAvisos);

        agregarAviso("La batalla ha comenzado.");
        return panel;
    }

    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_DORADO, 1),
                        new EmptyBorder(15, 12, 15, 12)
                )
        );
        panel.setPreferredSize(new Dimension(410, 0));

        JPanel panelRuleta = crearPanelEstilizado();

        ruletaComponente = new Ruleta(tablero, pieza -> {
            String nombrePieza = (pieza != null) ? pieza.getNombre() : "";
            lblRuletaResultado.setText(nombrePieza);
            lblPiezaSeleccionada.setText(nombrePieza);
            agregarAviso("Ruleta seleccionó: " + nombrePieza);
        }, turnoPerdido -> {
            if (turnoPerdido) {
                agregarAviso("No posees la pieza y agotaste tus giros. ¡Pierdes el turno!");
                JOptionPane.showMessageDialog(this, 
                    "No obtuviste una pieza válida y agotaste tus intentos.\n¡Pierdes el turno!", 
                    "Turno Perdido", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        ruletaComponente.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblRuletaResultado = new JLabel("Esperando giro...");
        lblRuletaResultado.setFont(new Font("Serif", Font.BOLD, 15));
        lblRuletaResultado.setForeground(COLOR_DORADO_CLARO);
        lblRuletaResultado.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelRuleta.add(Box.createRigidArea(new Dimension(0, 5)));
        panelRuleta.add(ruletaComponente);
        panelRuleta.add(Box.createRigidArea(new Dimension(0, 10)));
        panelRuleta.add(lblRuletaResultado);

        panel.add(panelRuleta);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel panelInformacion = crearPanelEstilizado();
        JLabel tituloInfo = crearTitulo("PIEZA SELECCIONADA");

        lblPiezaSeleccionada = new JLabel("Ninguna");
        lblPiezaSeleccionada.setFont(new Font("Serif", Font.BOLD, 17));
        lblPiezaSeleccionada.setForeground(COLOR_DORADO_CLARO);
        lblPiezaSeleccionada.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnVerInformacion = crearBotonGotico("VER INFORMACIÓN", COLOR_PANEL_CLARO);
        btnVerInformacion.setMaximumSize(new Dimension(230, 38));

        panelInformacion.add(tituloInfo);
        panelInformacion.add(Box.createRigidArea(new Dimension(0, 10)));
        panelInformacion.add(lblPiezaSeleccionada);
        panelInformacion.add(Box.createRigidArea(new Dimension(0, 10)));
        panelInformacion.add(btnVerInformacion);

        panel.add(panelInformacion);

        return panel;
    }

    private void mostrarInformacionPieza() {
        TipoPieza piezaSel = ruletaComponente.getResultadoSeleccionado();

        if (piezaSel == null) {
            mostrarAviso("INFORMACIÓN", "Primero debes girar la ruleta para seleccionar una pieza.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String informacion = tablero.obtenerInformacionPiezaEspecifica(piezaSel);
        mostrarAviso("INFORMACIÓN DE " + piezaSel.getNombre().toUpperCase(), informacion, JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarPanelTurno() {
        if (tablero.isTurnoJugador1()) {
            lblTurno.setText("TURNO: " + nombreJugador1.toUpperCase() + " • DORADAS");
            lblTurno.setForeground(COLOR_DORADO_CLARO); 
            agregarAviso("Turno de " + nombreJugador1 + " (Doradas).");
        } else {
            lblTurno.setText("TURNO: " + nombreJugador2.toUpperCase() + " • ROJAS");
            lblTurno.setForeground(COLOR_ROJO); 
            agregarAviso("Turno de " + nombreJugador2 + " (Rojas).");
        }
        actualizarPiezasPerdidas();
    }

    private void actualizarPiezasPerdidas() {
        int doradasTomadas = tablero.getDoradasTomadas();
        int rojasTomadas = tablero.getRojasTomadas();

        lblPerdidasDoradas.setText("DORADAS TOMADAS: " + doradasTomadas);
        lblPerdidasOscuras.setText("ROJAS TOMADAS: " + rojasTomadas);

        int perdidasTurnoActual = tablero.getPiezasPerdidasTurnoActual();
        if (ruletaComponente != null) {
            ruletaComponente.actualizarGirosPermitidos(perdidasTurnoActual);
        }
    }

    private void solicitarRendicion() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea retirarse?\n\nEl jugador contrario será declarado ganador.",
                "RENDIRSE",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            boolean ganoRojas = tablero.isTurnoJugador1(); 
            String usernameGanador = ganoRojas ? nombreJugador2 : nombreJugador1;
            String textoGanador = ganoRojas ? nombreJugador2 + " (ROJAS)" : nombreJugador1 + " (DORADAS)";

            int doradasTomadas = tablero.getDoradasTomadas();
            int rojasTomadas = tablero.getRojasTomadas();

            GestorUsuarios.registrarResultadoBatalla(nombreJugador1, nombreJugador2, doradasTomadas, rojasTomadas, usernameGanador);

            mostrarAviso("FIN DE LA PARTIDA", textoGanador + " ha ganado por rendición.\n(+3 Puntos)", JOptionPane.INFORMATION_MESSAGE);

            new MenuPrincipal().setVisible(true);
            this.dispose();
        }
    }

    private JPanel crearPanelEstilizado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_DORADO, 1),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private JLabel crearTitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Serif", Font.BOLD, 15));
        label.setForeground(COLOR_DORADO);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JLabel crearLabelNormal(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Serif", Font.BOLD, 12));
        label.setForeground(COLOR_TEXTO);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JButton crearBotonGotico(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Serif", Font.BOLD, 12));
        btn.setForeground(COLOR_DORADO);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_DORADO, 1),
                        new EmptyBorder(5, 12, 5, 12)
                )
        );
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void agregarAviso(String mensaje) {
        if (txtAvisos == null) return;
        String textoActual = txtAvisos.getText();
        if (!textoActual.isEmpty()) {
            txtAvisos.setText("• " + mensaje + "\n" + textoActual);
        } else {
            txtAvisos.setText("• " + mensaje);
        }
    }

    private void mostrarAviso(String titulo, String mensaje, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }
}
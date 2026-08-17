package proyectoprogra2_1par;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
/**
 *
 * @author David Suazo Palao
 */
public class MenuPrincipal extends JFrame {

    private Image imagenFondo;

    private final Color COLOR_PANEL = new Color(20, 16, 25, 220);
    private final Color COLOR_DORADO = new Color(212, 175, 55);
    private final Color COLOR_ROJO = new Color(90, 15, 20);

    public MenuPrincipal() {
        setTitle("Vampire Wargame - Menú Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(900, 700));

        cargarImagenFondo();

        JPanel panelContenedor = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imagenFondo != null) {
                    g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(18, 15, 20));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        JPanel cardMenu = new JPanel();
        cardMenu.setLayout(new BoxLayout(cardMenu, BoxLayout.Y_AXIS));
        cardMenu.setBackground(COLOR_PANEL);
        cardMenu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_DORADO, 2, true),
                BorderFactory.createEmptyBorder(45, 60, 45, 60)
        ));
        cardMenu.setPreferredSize(new Dimension(520, 560));

        Jugador actual = GestorUsuarios.getUsuarioLogueado();
        String nombreUser = (actual != null) ? actual.getUsername() : "Jugador";

        JLabel lblTitulo = new JLabel("MENÚ PRINCIPAL");
        lblTitulo.setFont(new Font("Cinzel", Font.BOLD, 30));
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblBienvenida = new JLabel("Bienvenido, " + nombreUser);
        lblBienvenida.setFont(new Font("Serif", Font.ITALIC, 16));
        lblBienvenida.setForeground(new Color(180, 170, 160));
        lblBienvenida.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnJugar = crearBotonGoticoGrande("JUGAR BATALLA", COLOR_ROJO);
        JButton btnMiCuenta = crearBotonGoticoGrande("MI CUENTA", new Color(40, 40, 50));
        JButton btnReportes = crearBotonGoticoGrande("REPORTES Y RANKING", new Color(40, 40, 50));
        JButton btnCerrarSesion = crearBotonGoticoGrande("CERRAR SESIÓN", new Color(25, 25, 30));

        cardMenu.add(lblTitulo);
        cardMenu.add(Box.createRigidArea(new Dimension(0, 8)));
        cardMenu.add(lblBienvenida);
        cardMenu.add(Box.createRigidArea(new Dimension(0, 45)));
        cardMenu.add(btnJugar);
        cardMenu.add(Box.createRigidArea(new Dimension(0, 18)));
        cardMenu.add(btnMiCuenta);
        cardMenu.add(Box.createRigidArea(new Dimension(0, 18)));
        cardMenu.add(btnReportes);
        cardMenu.add(Box.createRigidArea(new Dimension(0, 18)));
        cardMenu.add(btnCerrarSesion);

        panelContenedor.add(cardMenu);
        add(panelContenedor);

        btnJugar.addActionListener(e -> iniciarPartida());
        btnMiCuenta.addActionListener(e -> abrirMiCuenta());
        btnReportes.addActionListener(e -> abrirReportes());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }

    private void cargarImagenFondo() {
        try {
            imagenFondo = new ImageIcon(getClass().getResource("/proyectoprogra2_1par/imagenes/background.png")).getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }
    }

    private JButton crearBotonGoticoGrande(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(400, 50));
        btn.setPreferredSize(new Dimension(400, 50));
        btn.setFont(new Font("Serif", Font.BOLD, 15));
        btn.setForeground(COLOR_DORADO);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void iniciarPartida() {
        Jugador actual = GestorUsuarios.getUsuarioLogueado();
        String jugador1Nombre = (actual != null) ? actual.getUsername() : "Jugador 1";

        JLabel lblJ1Valor = new JLabel(jugador1Nombre);
        lblJ1Valor.setFont(new Font("Serif", Font.BOLD, 14));
        lblJ1Valor.setForeground(COLOR_DORADO);

        ArrayList<Jugador> listaUsuarios = GestorUsuarios.getUsuarios();
        DefaultComboBoxModel<String> modeloCombo = new DefaultComboBoxModel<>();

        if (listaUsuarios != null) {
            for (Jugador j : listaUsuarios) {
                if (!j.getUsername().equals(jugador1Nombre)) {
                    modeloCombo.addElement(j.getUsername());
                }
            }
        }

        if (modeloCombo.getSize() == 0) {
            modeloCombo.addElement("Sin oponentes registrados");
        }

        JComboBox<String> cmbJugador2 = new JComboBox<>(modeloCombo);
        cmbJugador2.setFont(new Font("Serif", Font.PLAIN, 14));

        JPanel panelConfig = new JPanel(new GridLayout(0, 1, 5, 5));
        panelConfig.add(new JLabel("Jugador 1 (Doradas - Tu Cuenta):"));
        panelConfig.add(lblJ1Valor);
        panelConfig.add(Box.createVerticalStrut(10));
        panelConfig.add(new JLabel("Seleccionar Oponente / Jugador 2 (Oscuras):"));
        panelConfig.add(cmbJugador2);

        int resultado = JOptionPane.showConfirmDialog(
                this, panelConfig, "Configuración de la Batalla",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (resultado == JOptionPane.OK_OPTION) {
            String j2 = (String) cmbJugador2.getSelectedItem();

            if (j2 == null || j2.equals("Sin oponentes registrados")) {
                JOptionPane.showMessageDialog(this, "Debes seleccionar un oponente valido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            VentanaPrincipal juego = new VentanaPrincipal(jugador1Nombre, j2);
            juego.setVisible(true);
            this.dispose();
        }
    }

    private void abrirMiCuenta() {
        new VentanaMiCuenta(this).setVisible(true);
    }

    private void abrirReportes() {
        new VentanaReportes(this).setVisible(true);
    }

    private void cerrarSesion() {
        GestorUsuarios.cerrarSesion();
        new VentanaLogin().setVisible(true);
        this.dispose();
    }
}
package proyectoprogra2_1par;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import javax.swing.*;
/**
 *
 * @author David Suazo Palao
 */
public class Ruleta extends JPanel {
    private double anguloActual = 0.0;
    private Timer timerAnimacion;
    private boolean girando = false;
    
    private TipoPieza[] opciones = {
        TipoPieza.HOMBRE_LOBO,
        TipoPieza.VAMPIRO,
        TipoPieza.MUERTE,
        TipoPieza.HOMBRE_LOBO,
        TipoPieza.VAMPIRO,
        TipoPieza.MUERTE
    };
    
    private String[] imagenesNombres = {
        "dark_lobo.png",
        "dark_vampiro.png",
        "dark_muerte.png",
        "dark_lobo.png",
        "dark_vampiro.png",
        "dark_muerte.png"
    };
    
    private Image[] imagenesSectores = new Image[6];
    
    private TipoPieza resultadoSeleccionado = null;
    private Tablero tableroAsociado;
    
    private Consumer<TipoPieza> onPiezaSeleccionada;
    private Consumer<Boolean> onTurnoPerdido;
    
    private int girosRealizadosTurno = 0;
    private int girosPermitidosMax = 1; // Base: 1 giro
    private boolean yaGiroExitoso = false;
    
    private JButton btnGirar;

    public Ruleta(Tablero tablero, Consumer<TipoPieza> onPiezaSeleccionada, Consumer<Boolean> onTurnoPerdido) {
        this.tableroAsociado = tablero;
        this.onPiezaSeleccionada = onPiezaSeleccionada;
        this.onTurnoPerdido = onTurnoPerdido;

        setPreferredSize(new Dimension(240, 280));
        setBackground(new Color(20, 17, 23));
        setLayout(new BorderLayout());

        cargarImagenes();

        JPanel panelNorte = new JPanel(new GridLayout(2, 1));
        panelNorte.setBackground(new Color(20, 17, 23));
        
        JLabel lblTitulo = new JLabel("RULETA", SwingConstants.CENTER);
        lblTitulo.setForeground(new Color(210, 180, 140));
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 15));
        
        JLabel lblInstruccion = new JLabel("Haz clic en GIRAR para tu turno", SwingConstants.CENTER);
        lblInstruccion.setForeground(new Color(160, 150, 130));
        lblInstruccion.setFont(new Font("Serif", Font.ITALIC, 11));
        
        panelNorte.add(lblTitulo);
        panelNorte.add(lblInstruccion);
        add(panelNorte, BorderLayout.NORTH);

        btnGirar = new JButton("GIRAR");
        btnGirar.setFocusPainted(false);
        btnGirar.setBackground(new Color(120, 95, 50));
        btnGirar.setForeground(Color.WHITE);
        btnGirar.setFont(new Font("Serif", Font.BOLD, 12));
        
        btnGirar.addActionListener(e -> {
            if (!girando && !yaGiroExitoso) {
                iniciarGiro();
            }
        });

        JPanel panelSur = new JPanel();
        panelSur.setBackground(new Color(20, 17, 23));
        panelSur.add(btnGirar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void cargarImagenes() {
        for (int i = 0; i < imagenesNombres.length; i++) {
            try {
                String ruta = "/proyectoprogra2_1par/imagenes/" + imagenesNombres[i];
                java.net.URL url = getClass().getResource(ruta);
                if (url != null) {
                    ImageIcon iconoOriginal = new ImageIcon(url);
                    imagenesSectores[i] = iconoOriginal.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
                }
            } catch (Exception e) {
                imagenesSectores[i] = null;
            }
        }
    }

    public void iniciarGiro() {
        if (girando || yaGiroExitoso) return;
        
        girando = true;
        btnGirar.setEnabled(false);
        
        double velocidadInicial = Math.random() * 20 + 35;
        final double[] velocidad = {velocidadInicial};

        timerAnimacion = new Timer(25, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                anguloActual += velocidad[0];
                velocidad[0] *= 0.97;

                if (velocidad[0] < 0.5) {
                    timerAnimacion.stop();
                    girando = false;
                    calcularResultadoFinal();
                }
                repaint();
            }
        });
        timerAnimacion.start();
    }

    private void calcularResultadoFinal() {
        int totalOpciones = opciones.length;
        double anguloPorcion = 360.0 / totalOpciones;
    
        double anguloNormalizado = (anguloActual % 360 + 360) % 360;
        double anguloAjustado = (360 - anguloNormalizado + 270) % 360;
        int indice = (int) (anguloAjustado / anguloPorcion);
    
        resultadoSeleccionado = opciones[indice % totalOpciones];

        if (onPiezaSeleccionada != null) {
            onPiezaSeleccionada.accept(resultadoSeleccionado);
        }

        boolean tienePieza = tableroAsociado.jugadorActualTienePieza(resultadoSeleccionado);
    
        if (tienePieza) {
            tableroAsociado.setTipoPiezaHabilitada(resultadoSeleccionado);
            yaGiroExitoso = true;
            btnGirar.setEnabled(false);
        } else {
            girosRealizadosTurno++;
        
            if (girosRealizadosTurno >= girosPermitidosMax) {
                if (onTurnoPerdido != null) {
                    onTurnoPerdido.accept(true);
                }
                // Cambia el turno una sola vez
                tableroAsociado.cambiarTurno();
                resetearSeleccion();
            } else {
                int restantes = girosPermitidosMax - girosRealizadosTurno;
                JOptionPane.showMessageDialog(this, 
                    "No tienes piezas vivas de tipo: " + resultadoSeleccionado.getNombre() + ".\nTe queda(n) " + restantes + " intento(s).", 
                    "Giro Inválido", JOptionPane.INFORMATION_MESSAGE);
                btnGirar.setEnabled(true);
            }
        }
    }

    public void resetearSeleccion() {
        resultadoSeleccionado = null;
        girosRealizadosTurno = 0;
        yaGiroExitoso = false;
        btnGirar.setEnabled(true);
        repaint();
    }

    public void actualizarGirosPermitidos(int piezasMuertas) {
        this.girosPermitidosMax = 1 + (piezasMuertas / 2);
    }

    public TipoPieza getResultadoSeleccionado() {
        return resultadoSeleccionado;
    }

    public int getGirosPermitidosMax() {
        return girosPermitidosMax;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        int diametro = Math.min(ancho, alto - 50) - 20;
        int x = (ancho - diametro) / 2;
        int y = 45 + (alto - 50 - diametro) / 2;

        int totalOpciones = opciones.length;
        double anguloPorcion = 360.0 / totalOpciones;

        Color[] coloresSectores = {
            new Color(210, 180, 140), new Color(50, 50, 50),
            new Color(180, 140, 100), new Color(70, 70, 70),
            new Color(150, 110, 70),  new Color(30, 30, 30)
        };

        double anguloAcumulado = anguloActual;
        for (int i = 0; i < totalOpciones; i++) {
            g2d.setColor(coloresSectores[i % coloresSectores.length]);
            g2d.fillArc(x, y, diametro, diametro, (int) anguloAcumulado, (int) anguloPorcion);

            g2d.setColor(Color.BLACK);
            g2d.drawArc(x, y, diametro, diametro, (int) anguloAcumulado, (int) anguloPorcion);

            if (imagenesSectores[i] != null) {
                double anguloMedioRad = Math.toRadians(anguloAcumulado + anguloPorcion / 2.0);
                int radioCentro = diametro / 3;
                int imgX = (ancho / 2) + (int) (radioCentro * Math.cos(anguloMedioRad)) - 32;
                int imgY = (y + diametro / 2) - (int) (radioCentro * Math.sin(anguloMedioRad)) - 32;

                g2d.drawImage(imagenesSectores[i], imgX, imgY, this);
            }

            anguloAcumulado += anguloPorcion;
        }

        g2d.setColor(Color.RED);
        int[] xPoints = {ancho / 2 - 8, ancho / 2 + 8, ancho / 2};
        int[] yPoints = {y - 3, y - 3, y + 8};
        g2d.fillPolygon(xPoints, yPoints, 3);
    }
}
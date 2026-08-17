package proyectoprogra2_1par;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Tablero extends JPanel {

    private final int FILAS = 6;
    private final int COLUMNAS = 6;
    private Pieza[][] matrizTablero;
    
    private Equipo equipo1; // Doradas (Jugador 1 - Abajo)
    private Equipo equipo2; // Rojas (Jugador 2 - Arriba)

    private boolean turnoJugador1;
    private TipoPieza tipoPiezaHabilitada;
    private Pieza piezaSeleccionada;
    
    private enum ModoAccion {
        NORMAL,             // Mover o atacar normal (1 casilla o rango del lobo)
        INVOCAR_ZOMBIE,     // Muerte: Casilla vacía en cualquier lugar
        LANZA_MUERTE,       // Muerte: Ataque a 2 casillas que ignora escudo
        ABSORBER_SANGRE     // Vampiro: Enemigo en casilla adyacente
    }
    private ModoAccion modoAccion = ModoAccion.NORMAL;
    
    private Runnable onCambioTurno;
    private Consumer<String> onAviso;
    private Consumer<String> onVictoria;
    
    public void setOnVictoria(Consumer<String> onVictoria) {
        this.onVictoria = onVictoria;
    }

    // Colores del tablero
    private final Color COLOR_CASILLA_CLARA = new Color(215, 201, 177); 
    private final Color COLOR_CASILLA_OSCURA = new Color(28, 28, 28);    
    private final Color COLOR_BORDE_TABLERO = new Color(212, 175, 55);   

    // Indicadores visuales de casillas completas
    private final Color COLOR_SELECCION = new Color(212, 175, 55, 140);
    private final Color COLOR_MOVIMIENTO_VALIDO = new Color(40, 180, 70, 150); 
    private final Color COLOR_ATAQUE_VALIDO = new Color(220, 30, 40, 160);     
    private final Color COLOR_INVOCAR_VALIDO = new Color(30, 144, 255, 150);   
    private final Color COLOR_LANZA_VALIDO = new Color(255, 140, 0, 180);      
    private final Color COLOR_ABSORBER_VALIDO = new Color(180, 20, 90, 170);   

    private Map<String, Image> imagenesPiezas;

    public Tablero() {
        this.equipo1 = new Equipo("Doradas", "Dorado");
        this.equipo2 = new Equipo("Rojas", "Rojo");
        this.matrizTablero = new Pieza[FILAS][COLUMNAS];
        this.turnoJugador1 = true;
        this.tipoPiezaHabilitada = null;
        this.piezaSeleccionada = null;
        this.modoAccion = ModoAccion.NORMAL;
        this.imagenesPiezas = new HashMap<>();

        setPreferredSize(new Dimension(580, 580));
        setBackground(new Color(18, 15, 20));

        ToolTipManager.sharedInstance().registerComponent(this);
        ToolTipManager.sharedInstance().setInitialDelay(100);
        ToolTipManager.sharedInstance().setDismissDelay(5000);

        cargarImagenes();
        inicializarPiezas();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                manejarClic(e.getX(), e.getY());
            }
        });
    }

    private void cargarImagenes() {
        String[] nombres = {
            "gold_lobo.png", "gold_vampiro.png", "gold_muerte.png", "gold_zombie.png",
            "rojo_lobo.png", "rojo_vampiro.png", "rojo_muerte.png", "rojo_zombie.png"
        };

        for (String nombre : nombres) {
            try {
                java.net.URL url = getClass().getResource("/proyectoprogra2_1par/imagenes/" + nombre);
                if (url != null) {
                    imagenesPiezas.put(nombre, new ImageIcon(url).getImage());
                }
            } catch (Exception ignored) {}
        }
    }

    public void inicializarPiezas() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                matrizTablero[f][c] = null;
            }
        }

        // Fila 0: Equipo 2 (Rojas - Arriba)
        matrizTablero[0][0] = new HombreLobo(equipo2, 0, 0);
        matrizTablero[0][1] = new Vampiro(equipo2, 0, 1);
        matrizTablero[0][2] = new Necromante(equipo2, 0, 2);
        matrizTablero[0][3] = new Necromante(equipo2, 0, 3);
        matrizTablero[0][4] = new Vampiro(equipo2, 0, 4);
        matrizTablero[0][5] = new HombreLobo(equipo2, 0, 5);

        // Fila 5: Equipo 1 (Doradas - Abajo)
        matrizTablero[5][0] = new HombreLobo(equipo1, 5, 0);
        matrizTablero[5][1] = new Vampiro(equipo1, 5, 1);
        matrizTablero[5][2] = new Necromante(equipo1, 5, 2);
        matrizTablero[5][3] = new Necromante(equipo1, 5, 3);
        matrizTablero[5][4] = new Vampiro(equipo1, 5, 4);
        matrizTablero[5][5] = new HombreLobo(equipo1, 5, 5);
    }

    private void avisar(String mensaje) {
        if (onAviso != null) {
            onAviso.accept(mensaje);
        }
    }

    public boolean esCaminoDespejado(int f1, int c1, int f2, int c2) {
        int dF = f2 - f1;
        int dC = c2 - c1;
        int stepF = Integer.compare(dF, 0);
        int stepC = Integer.compare(dC, 0);

        if (Math.abs(dF) == 2 || Math.abs(dC) == 2) {
            if (Math.abs(dF) == Math.abs(dC) || dF == 0 || dC == 0) {
                int midF = f1 + stepF;
                int midC = c1 + stepC;
                if (matrizTablero[midF][midC] != null) {
                    return false; 
                }
            }
        }
        return true;
    }

    private boolean esRangoLanza(int f1, int c1, int f2, int c2) {
        int dF = Math.abs(f1 - f2);
        int dC = Math.abs(c1 - c2);
        boolean distanciaValida = ((dF == 2 && dC == 0) || (dF == 0 && dC == 2) || (dF == 2 && dC == 2));
        return distanciaValida && esCaminoDespejado(f1, c1, f2, c2);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int tamCasilla = Math.min(getWidth(), getHeight()) / FILAS;
        int offsetX = (getWidth() - tamCasilla * COLUMNAS) / 2;
        int offsetY = (getHeight() - tamCasilla * FILAS) / 2;

        int c = (event.getX() - offsetX) / tamCasilla;
        int f = (event.getY() - offsetY) / tamCasilla;

        if (f >= 0 && f < FILAS && c >= 0 && c < COLUMNAS) {
            Pieza p = matrizTablero[f][c];
            if (p != null && p.estaViva()) {
                String colorTexto = p.getEquipo().equals(equipo1) ? "#d4af37" : "#ff5555";
                return "<html><body style='background-color:#201c24; color:#f0f0f0; padding:5px; font-family:sans-serif;'>"
                        + "<b style='color:" + colorTexto + "; font-size:13px;'>" + p.getTipo().getNombre().toUpperCase() + "</b><br>"
                        + "<span style='font-size:10px; color:#aaa;'>Equipo: " + p.getEquipo().getNombre() + "</span><br>"
                        + "<hr style='border:1px solid #444; margin:4px 0;'>"
                        + "❤️ <b>Vida:</b> " + p.getVida() + "<br>"
                        + "🛡️ <b>Escudo:</b> " + p.getEscudo() + "<br>"
                        + "⚔️ <b>Ataque:</b> " + p.getAtaque()
                        + "</body></html>";
            }
        }
        return null;
    }

    private void manejarClic(int mouseX, int mouseY) {
        int tamCasilla = Math.min(getWidth(), getHeight()) / FILAS;
        int offsetX = (getWidth() - tamCasilla * COLUMNAS) / 2;
        int offsetY = (getHeight() - tamCasilla * FILAS) / 2;

        int c = (mouseX - offsetX) / tamCasilla;
        int f = (mouseY - offsetY) / tamCasilla;

        if (f < 0 || f >= FILAS || c < 0 || c >= COLUMNAS) {
            if (piezaSeleccionada != null) {
                avisar("Selección cancelada.");
            }
            piezaSeleccionada = null;
            modoAccion = ModoAccion.NORMAL;
            repaint();
            return;
        }

        if (tipoPiezaHabilitada == null) {
            JOptionPane.showMessageDialog(this, "¡Debes girar la ruleta primero!", "Ruleta Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Equipo equipoActual = turnoJugador1 ? equipo1 : equipo2;
        Pieza piezaClickeada = matrizTablero[f][c];

        // 1. CANCELAR O CAMBIAR DE PIEZA PROPIA
        if (piezaClickeada != null && piezaClickeada.getEquipo().equals(equipoActual)) {
            if (piezaSeleccionada == piezaClickeada) {
                avisar("Acción cancelada.");
                piezaSeleccionada = null;
                modoAccion = ModoAccion.NORMAL;
                repaint();
                return;
            }

            boolean permitida = false;
            if (tipoPiezaHabilitada == TipoPieza.MUERTE) {
                permitida = (piezaClickeada.getTipo() == TipoPieza.MUERTE || piezaClickeada.getTipo() == TipoPieza.ZOMBIE);
            } else {
                permitida = (piezaClickeada.getTipo() == tipoPiezaHabilitada);
            }

            if (permitida) {
                if (piezaClickeada instanceof Necromante) {
                    String[] opciones = {
                        "🏃 Mover / Atacar (1 casilla)", 
                        "🗡️ Lanza a Distancia (2 casillas - Ignora Escudo)", 
                        "🧟 Invocar Zombie", 
                        "❌ Cancelar"
                    };
                    int sel = JOptionPane.showOptionDialog(
                            this,
                            "¿Qué acción deseas realizar con tu Muerte?",
                            "Menú de Muerte",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            opciones,
                            opciones[0]
                    );

                    if (sel == 0) {
                        piezaSeleccionada = piezaClickeada;
                        modoAccion = ModoAccion.NORMAL;
                    } else if (sel == 1) {
                        piezaSeleccionada = piezaClickeada;
                        modoAccion = ModoAccion.LANZA_MUERTE;
                        avisar("Modo Lanza: Haz clic en un enemigo naranja a 2 casillas (ignora escudo).");
                    } else if (sel == 2) {
                        piezaSeleccionada = piezaClickeada;
                        modoAccion = ModoAccion.INVOCAR_ZOMBIE;
                        avisar("Modo Invocación: Haz clic en cualquier casilla azul vacía.");
                    } else {
                        piezaSeleccionada = null;
                        modoAccion = ModoAccion.NORMAL;
                    }
                } 
                else if (piezaClickeada instanceof Vampiro) {
                    String[] opciones = {"🏃 Mover / Atacar (3 Daño)", "🩸 Absorber Sangre (+1 Vida / -1 Daño)", "❌ Cancelar"};
                    int sel = JOptionPane.showOptionDialog(
                            this,
                            "¿Qué acción deseas realizar con tu Vampiro?",
                            "Menú de Vampiro",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            opciones,
                            opciones[0]
                    );

                    if (sel == 0) {
                        piezaSeleccionada = piezaClickeada;
                        modoAccion = ModoAccion.NORMAL;
                    } else if (sel == 1) {
                        if (!hayEnemigosAdyacentes(piezaClickeada.getFila(), piezaClickeada.getColumna(), equipoActual)) {
                            JOptionPane.showMessageDialog(this, "No hay ningún enemigo adyacente cerca.\nPuedes moverte o atacar normalmente.", "Sin Objetivos", JOptionPane.INFORMATION_MESSAGE);
                            piezaSeleccionada = piezaClickeada;
                            modoAccion = ModoAccion.NORMAL;
                        } else {
                            piezaSeleccionada = piezaClickeada;
                            modoAccion = ModoAccion.ABSORBER_SANGRE;
                            avisar("Modo Absorción: Haz clic en el enemigo morado adyacente.");
                        }
                    } else {
                        piezaSeleccionada = null;
                        modoAccion = ModoAccion.NORMAL;
                    }
                } 
                else {
                    piezaSeleccionada = piezaClickeada;
                    modoAccion = ModoAccion.NORMAL;
                }
                repaint();
                return;
            }
        }

        // 2. INVOCAR ZOMBIE
        if (modoAccion == ModoAccion.INVOCAR_ZOMBIE && piezaSeleccionada instanceof Necromante) {
            if (piezaClickeada == null) {
                Zombie nuevoZombie = new Zombie(piezaSeleccionada.getEquipo(), f, c);
                matrizTablero[f][c] = nuevoZombie;
                ((Necromante) piezaSeleccionada).agregarZombieControlado(nuevoZombie);

                avisar(piezaSeleccionada.getTipo().getNombre() + " (" + piezaSeleccionada.getEquipo().getNombre()
                        + ") invocó un Zombie en [" + (f + 1) + "," + (c + 1) + "].");

                piezaSeleccionada = null;
                modoAccion = ModoAccion.NORMAL;
                cambiarTurno();
            } else {
                avisar("Invocación cancelada.");
                piezaSeleccionada = null;
                modoAccion = ModoAccion.NORMAL;
            }
            repaint();
            return;
        }

        // 3. LANZA A DISTANCIA (MUERTE)
        if (modoAccion == ModoAccion.LANZA_MUERTE && piezaSeleccionada instanceof Necromante) {
            if (piezaClickeada != null && !piezaClickeada.getEquipo().equals(equipoActual)) {
                if (esRangoLanza(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                    int danoLanza = piezaSeleccionada.getAtaque();
                    piezaClickeada.recibirDano(danoLanza, true);

                    avisar("¡" + piezaSeleccionada.getTipo().getNombre() + " lanzó su Lanza contra " 
                            + piezaClickeada.getTipo().getNombre() + " causando " + danoLanza + " de daño directo!");

                    if (!piezaClickeada.estaViva()) {
                        avisar("¡" + piezaClickeada.getTipo().getNombre() + " ha sido derrotada por la Lanza!");
                        matrizTablero[f][c] = null;
                        if (piezaClickeada instanceof Necromante) {
                            ((Necromante) piezaClickeada).morir();
                        }
                    }
                    
                    piezaSeleccionada = null;
                    modoAccion = ModoAccion.NORMAL;

                    if (!verificarCondicionVictoria()) {
                        cambiarTurno();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "El objetivo debe estar a 2 casillas sin obstáculos en medio.", "Rango Inválido", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                piezaSeleccionada = null;
                modoAccion = ModoAccion.NORMAL;
            }
            repaint();
            return;
        }

        // 4. ABSORCIÓN DE SANGRE (VAMPIRO)
        if (modoAccion == ModoAccion.ABSORBER_SANGRE && piezaSeleccionada instanceof Vampiro) {
            if (piezaClickeada != null && !piezaClickeada.getEquipo().equals(equipoActual)) {
                if (esCasillaAdyacente(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                    piezaClickeada.recibirDano(1, false);
                    piezaSeleccionada.curar(1);

                    avisar(piezaSeleccionada.getTipo().getNombre() + " absorbió 1 pt de vida a " + piezaClickeada.getTipo().getNombre() + ".");

                    if (!piezaClickeada.estaViva()) {
                        avisar("¡" + piezaClickeada.getTipo().getNombre() + " fue derrotada!");
                        matrizTablero[f][c] = null;
                        if (piezaClickeada instanceof Necromante) {
                            ((Necromante) piezaClickeada).morir();
                        }
                    }

                    piezaSeleccionada = null;
                    modoAccion = ModoAccion.NORMAL;

                    if (!verificarCondicionVictoria()) {
                        cambiarTurno();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Solo puedes absorber sangre de un enemigo adyacente.", "Rango Inválido", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                piezaSeleccionada = null;
                modoAccion = ModoAccion.NORMAL;
            }
            repaint();
            return;
        }

        // 5. ACCIÓN NORMAL (MOVER O ATACAR)
        if (piezaSeleccionada != null && modoAccion == ModoAccion.NORMAL) {
            // A. MOVER A CASILLA VACÍA
            if (piezaClickeada == null) {
                if (piezaSeleccionada.esMovimientoValido(f, c) && esCaminoDespejado(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                    int filaOrigen = piezaSeleccionada.getFila();
                    int colOrigen = piezaSeleccionada.getColumna();

                    matrizTablero[filaOrigen][colOrigen] = null;
                    piezaSeleccionada.setPosicion(f, c);
                    matrizTablero[f][c] = piezaSeleccionada;

                    avisar(piezaSeleccionada.getTipo().getNombre() + " (" + piezaSeleccionada.getEquipo().getNombre()
                            + ") se movió a [" + (f + 1) + "," + (c + 1) + "].");

                    piezaSeleccionada = null;
                    cambiarTurno(); // Cambia turno una sola vez al mover
                } else {
                    piezaSeleccionada = null;
                }
            }
            // B. ATACAR A ENEMIGO
            else if (!piezaClickeada.getEquipo().equals(equipoActual)) {
                if (piezaSeleccionada.esAtaqueValido(f, c) && esCaminoDespejado(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                    ejecutarAtaqueNormal(piezaSeleccionada, piezaClickeada, f, c);
                    piezaSeleccionada = null;
                    // Solo cambia el turno si la partida no ha terminado
                    if (!verificarCondicionVictoria()) {
                        cambiarTurno();
                    }
                } else {
                    piezaSeleccionada = null;
                }
            }
            repaint();
        }
    }

    private boolean hayEnemigosAdyacentes(int f, int c, Equipo miEquipo) {
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (df == 0 && dc == 0) continue;
                int nf = f + df;
                int nc = c + dc;
                if (nf >= 0 && nf < FILAS && nc >= 0 && nc < COLUMNAS) {
                    Pieza p = matrizTablero[nf][nc];
                    if (p != null && p.estaViva() && !p.getEquipo().equals(miEquipo)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean esCasillaAdyacente(int f1, int c1, int f2, int c2) {
        int dF = Math.abs(f1 - f2);
        int dC = Math.abs(c1 - c2);
        return (dF <= 1 && dC <= 1) && !(dF == 0 && dC == 0);
    }

    private void ejecutarAtaqueNormal(Pieza atacante, Pieza victima, int fDestino, int cDestino) {
        int dano = atacante.getAtaque();
        victima.recibirDano(dano, false);

        avisar(atacante.getTipo().getNombre() + " atacó a " + victima.getTipo().getNombre() + " causando " + dano + " de daño.");

        if (!victima.estaViva()) {
            avisar("¡" + victima.getTipo().getNombre() + " ha sido eliminada!");
            matrizTablero[fDestino][cDestino] = null;

            if (victima instanceof Necromante) {
                Necromante necromanteMuerto = (Necromante) victima;
                necromanteMuerto.morir();
                for (Zombie z : necromanteMuerto.getZombiesInvocados()) {
                    if (z != null) {
                        matrizTablero[z.getFila()][z.getColumna()] = null;
                    }
                }
                avisar("Los zombies de la Muerte fueron destruidos.");
            }
        }
    }

    private boolean verificarCondicionVictoria() {
        int doradasVivas = 6 - getDoradasTomadas();
        int rojasVivas = 6 - getRojasTomadas();

        if (doradasVivas <= 0) {
            avisar("¡Las Sombras (Rojas) han ganado la batalla!");
            if (onVictoria != null) {
                onVictoria.accept("Rojas");
            }
            return true;
        } else if (rojasVivas <= 0) {
            avisar("¡El Reino Dorado ha ganado la batalla!");
            if (onVictoria != null) {
                onVictoria.accept("Doradas");
            }
            return true;
        }
        return false;
    }

    public boolean jugadorActualTienePieza(TipoPieza tipo) {
        Equipo actual = turnoJugador1 ? equipo1 : equipo2;
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Pieza p = matrizTablero[f][c];
                if (p != null && p.estaViva() && p.getEquipo().equals(actual)) {
                    if (tipo == TipoPieza.MUERTE) {
                        if (p.getTipo() == TipoPieza.MUERTE || p.getTipo() == TipoPieza.ZOMBIE) return true;
                    } else if (p.getTipo() == tipo) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void cambiarTurno() {
        turnoJugador1 = !turnoJugador1;
        tipoPiezaHabilitada = null;
        piezaSeleccionada = null;
        modoAccion = ModoAccion.NORMAL;
        if (onCambioTurno != null) {
            onCambioTurno.run();
        }
        repaint();
    }

    public int getDoradasTomadas() {
        int activas = 0;
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Pieza p = matrizTablero[f][c];
                if (p != null && p.estaViva() && p.getEquipo().equals(equipo1) && p.getTipo() != TipoPieza.ZOMBIE) {
                    activas++;
                }
            }
        }
        return Math.max(0, 6 - activas);
    }

    public int getRojasTomadas() {
        int activas = 0;
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Pieza p = matrizTablero[f][c];
                if (p != null && p.estaViva() && p.getEquipo().equals(equipo2) && p.getTipo() != TipoPieza.ZOMBIE) {
                    activas++;
                }
            }
        }
        return Math.max(0, 6 - activas);
    }

    public int getPiezasPerdidasTurnoActual() {
        return turnoJugador1 ? getDoradasTomadas() : getRojasTomadas();
    }

    public String obtenerInformacionPiezaEspecifica(TipoPieza tipo) {
        if (tipo == TipoPieza.HOMBRE_LOBO) {
            return "HOMBRE LOBO\nAtaque: 5 | Vida: 5 | Escudo: 2\nMovimiento: Salto hasta 2 casillas.";
        } else if (tipo == TipoPieza.VAMPIRO) {
            return "VAMPIRO\nAtaque: 3 | Vida: 4 | Escudo: 5\nMovimiento: 1 casilla.\nHabilidad: Absorción de Sangre (-1 daño, +1 vida).";
        } else if (tipo == TipoPieza.MUERTE) {
            return "MUERTE\nAtaque: 4 | Vida: 3 | Escudo: 1\nMovimiento: 1 casilla.\nHabilidades: Lanza (2 casillas, ignora escudo) e Invocar Zombie.";
        } else if (tipo == TipoPieza.ZOMBIE) {
            return "ZOMBIE\nAtaque: 1 | Vida: 1 | Escudo: 0\nMovimiento: NO se mueve. Ataca a 1 casilla.";
        }
        return "-";
    }

    public boolean isTurnoJugador1() { return turnoJugador1; }
    public void setTipoPiezaHabilitada(TipoPieza tipo) { this.tipoPiezaHabilitada = tipo; }
    public void setOnCambioTurno(Runnable r) { this.onCambioTurno = r; }
    public void setOnAviso(Consumer<String> onAviso) { this.onAviso = onAviso; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int tamCasilla = Math.min(getWidth(), getHeight()) / FILAS;
        int offsetX = (getWidth() - tamCasilla * COLUMNAS) / 2;
        int offsetY = (getHeight() - tamCasilla * FILAS) / 2;

        g2.setColor(COLOR_BORDE_TABLERO);
        g2.drawRect(offsetX - 2, offsetY - 2, tamCasilla * COLUMNAS + 4, tamCasilla * FILAS + 4);

        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                int x = offsetX + c * tamCasilla;
                int y = offsetY + f * tamCasilla;

                if ((f + c) % 2 == 0) {
                    g2.setColor(COLOR_CASILLA_CLARA);
                } else {
                    g2.setColor(COLOR_CASILLA_OSCURA);
                }
                g2.fillRect(x, y, tamCasilla, tamCasilla);

                // 1. Resaltar pieza seleccionada
                if (piezaSeleccionada != null && piezaSeleccionada.getFila() == f && piezaSeleccionada.getColumna() == c) {
                    g2.setColor(COLOR_SELECCION);
                    g2.fillRect(x, y, tamCasilla, tamCasilla);
                } 
                // 2. Resaltar opciones de acción
                else if (piezaSeleccionada != null) {
                    Pieza destino = matrizTablero[f][c];

                    // MODO INVOCAR ZOMBIE (Azul en casillas vacías)
                    if (modoAccion == ModoAccion.INVOCAR_ZOMBIE) {
                        if (destino == null) {
                            g2.setColor(COLOR_INVOCAR_VALIDO);
                            g2.fillRect(x, y, tamCasilla, tamCasilla);
                            g2.setColor(new Color(0, 191, 255));
                            g2.drawRect(x + 1, y + 1, tamCasilla - 2, tamCasilla - 2);
                        }
                    } 
                    // MODO LANZA A DISTANCIA (Naranja en enemigos a 2 casillas)
                    else if (modoAccion == ModoAccion.LANZA_MUERTE) {
                        if (destino != null && !destino.getEquipo().equals(piezaSeleccionada.getEquipo()) && esRangoLanza(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                            g2.setColor(COLOR_LANZA_VALIDO);
                            g2.fillRect(x, y, tamCasilla, tamCasilla);
                            g2.setColor(Color.ORANGE);
                            g2.drawRect(x + 1, y + 1, tamCasilla - 2, tamCasilla - 2);
                        }
                    } 
                    // MODO ABSORBER SANGRE (Morado en enemigos adyacentes)
                    else if (modoAccion == ModoAccion.ABSORBER_SANGRE) {
                        if (destino != null && !destino.getEquipo().equals(piezaSeleccionada.getEquipo()) && esCasillaAdyacente(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                            g2.setColor(COLOR_ABSORBER_VALIDO);
                            g2.fillRect(x, y, tamCasilla, tamCasilla);
                            g2.setColor(new Color(255, 20, 147));
                            g2.drawRect(x + 1, y + 1, tamCasilla - 2, tamCasilla - 2);
                        }
                    } 
                    // MODO NORMAL (Verde para mover, Rojo para atacar con camino despejado)
                    else {
                        if (destino == null && piezaSeleccionada.esMovimientoValido(f, c) && esCaminoDespejado(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                            g2.setColor(COLOR_MOVIMIENTO_VALIDO);
                            g2.fillRect(x, y, tamCasilla, tamCasilla);
                            g2.setColor(new Color(40, 220, 80));
                            g2.drawRect(x + 1, y + 1, tamCasilla - 2, tamCasilla - 2);
                        } else if (destino != null && !destino.getEquipo().equals(piezaSeleccionada.getEquipo()) && piezaSeleccionada.esAtaqueValido(f, c) && esCaminoDespejado(piezaSeleccionada.getFila(), piezaSeleccionada.getColumna(), f, c)) {
                            g2.setColor(COLOR_ATAQUE_VALIDO);
                            g2.fillRect(x, y, tamCasilla, tamCasilla);
                            g2.setColor(Color.RED);
                            g2.drawRect(x + 1, y + 1, tamCasilla - 2, tamCasilla - 2);
                        }
                    }
                }

                // Dibujar imagen de la pieza
                Pieza p = matrizTablero[f][c];
                if (p != null && p.estaViva()) {
                    dibujarPieza(g2, p, x, y, tamCasilla);
                }
            }
        }
    }

    private void dibujarPieza(Graphics2D g2, Pieza p, int x, int y, int tam) {
        boolean esDorado = p.getEquipo().equals(equipo1);
        String prefijo = esDorado ? "gold_" : "rojo_";
        String tipoNom = "";

        if (p.getTipo() == TipoPieza.HOMBRE_LOBO) tipoNom = "lobo.png";
        else if (p.getTipo() == TipoPieza.VAMPIRO) tipoNom = "vampiro.png";
        else if (p.getTipo() == TipoPieza.MUERTE) tipoNom = "muerte.png";
        else if (p.getTipo() == TipoPieza.ZOMBIE) tipoNom = "zombie.png";

        Image img = imagenesPiezas.get(prefijo + tipoNom);
        int padding = 8;
        int tamImg = tam - (padding * 2);

        if (img != null) {
            g2.drawImage(img, x + padding, y + padding, tamImg, tamImg, this);
        } else {
            g2.setColor(esDorado ? COLOR_BORDE_TABLERO : new Color(180, 40, 50));
            g2.fillOval(x + 12, y + 10, tam - 24, tam - 24);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Serif", Font.BOLD, 12));
            String inicial = p.getTipo().getNombre().substring(0, 1);
            g2.drawString(inicial, x + tam / 2 - 4, y + tam / 2 + 4);
        }
    }
}
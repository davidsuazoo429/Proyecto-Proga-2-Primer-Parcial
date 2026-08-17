/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoprogra2_1par;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class VentanaLogin extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private boolean passwordVisible = false;

    private CardLayout cardLayout;
    private JPanel panelCentro;
    private JPanel panelMenuPrincipal;
    private JPanel panelFormulario;
    private JLabel lblTituloForm;

    private Image imagenFondo;

    private final Color COLOR_PANEL = new Color(20, 16, 25, 220); 
    private final Color COLOR_DORADO = new Color(212, 175, 55);
    private final Color COLOR_ROJO_SANGRE = new Color(90, 15, 20);
    private final Color COLOR_TEXTO = new Color(220, 220, 220);

    public VentanaLogin() {
        setTitle("Vampire Wargame - Menú Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));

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

        cardLayout = new CardLayout();
        panelCentro = new JPanel(cardLayout);
        panelCentro.setOpaque(false);

        panelMenuPrincipal = crearPanelMenuPrincipal();
        panelFormulario = crearPanelFormulario();

        panelCentro.add(panelMenuPrincipal, "MENU");
        panelCentro.add(panelFormulario, "FORMULARIO");

        panelContenedor.add(panelCentro);
        add(panelContenedor);
    }

    private void cargarImagenFondo() {
        try {
            imagenFondo = new ImageIcon(getClass().getResource("/proyectoprogra2_1par/imagenes/background.png")).getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }
    }

    private JPanel crearPanelMenuPrincipal() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_DORADO, 2, true),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(425, 420));

        JLabel lblTitulo = new JLabel("VAMPIRE WARGAME");
        lblTitulo.setFont(new Font("Cinzel", Font.BOLD, 26));
        lblTitulo.setForeground(COLOR_DORADO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("ACCESO AL REYNO DE LAS SOMBRAS");
        lblSubtitulo.setFont(new Font("Serif", Font.ITALIC, 12));
        lblSubtitulo.setForeground(new Color(150, 140, 130));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnIrLogin = crearBotonGotico("INICIAR SESIÓN", COLOR_ROJO_SANGRE);
        JButton btnIrRegistro = crearBotonGotico("CREAR CUENTA", new Color(40, 35, 45));
        JButton btnSalir = crearBotonGotico("SALIR", new Color(25, 20, 25));

        card.add(lblTitulo);
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 40)));
        card.add(btnIrLogin);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(btnIrRegistro);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(btnSalir);

        btnIrLogin.addActionListener(e -> {
            if (!GestorUsuarios.hayCuentasRegistradas()) {
                JOptionPane.showMessageDialog(this, 
                    "No has creado ninguna cuenta todavía.\nPor favor, selecciona 'Crear Cuenta' primero.", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            lblTituloForm.setText("INICIAR SESIÓN");
            cambiarVista("FORMULARIO");
        });

        btnIrRegistro.addActionListener(e -> {
            lblTituloForm.setText("REGISTRO DE NUEVO JUGADOR");
            cambiarVista("FORMULARIO");
        });

        btnSalir.addActionListener(e -> System.exit(0));

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private JPanel crearPanelFormulario() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_DORADO, 2, true),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        card.setPreferredSize(new Dimension(425, 460));

        lblTituloForm = new JLabel("INICIAR SESIÓN");
        lblTituloForm.setFont(new Font("Cinzel", Font.BOLD, 22));
        lblTituloForm.setForeground(COLOR_DORADO);
        lblTituloForm.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUser = crearLabelFormulario("NOMBRE DE JUGADOR:");
        txtUsuario = crearTextField();

        JLabel lblPass = crearLabelFormulario("CONTRASEÑA (5 CARACTERES):");
        
        JPanel panelPassContainer = new JPanel(new BorderLayout(5, 0));
        panelPassContainer.setMaximumSize(new Dimension(320, 35));
        panelPassContainer.setPreferredSize(new Dimension(320, 35));
        panelPassContainer.setOpaque(false);

        txtPassword = new JPasswordField();
        estilizarCampoTexto(txtPassword);
        panelPassContainer.add(txtPassword, BorderLayout.CENTER);

        JButton btnVerPass = new JButton("👁");
        btnVerPass.setPreferredSize(new Dimension(45, 35));
        btnVerPass.setBackground(new Color(40, 35, 45));
        btnVerPass.setForeground(COLOR_DORADO);
        btnVerPass.setFocusPainted(false);
        btnVerPass.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        btnVerPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerPass.setToolTipText("Mostrar/Ocultar contraseña");
        
        btnVerPass.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                txtPassword.setEchoChar((char) 0);
                btnVerPass.setText("🔒");
            } else {
                txtPassword.setEchoChar('•');
                btnVerPass.setText("👁");
            }
        });
        panelPassContainer.add(btnVerPass, BorderLayout.EAST);

        JButton btnEjecutarAccion = crearBotonGotico("ACEPTAR", COLOR_ROJO_SANGRE);
        JButton btnVolverMenu = crearBotonGotico("VOLVER AL MENÚ", new Color(30, 25, 35));

        card.add(lblTituloForm);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(lblUser);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(txtUsuario);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblPass);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(panelPassContainer);
        card.add(Box.createRigidArea(new Dimension(0, 25)));
        card.add(btnEjecutarAccion);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(btnVolverMenu);

        btnEjecutarAccion.addActionListener(e -> {
            if (lblTituloForm.getText().contains("INICIAR")) {
                ingresar();
            } else {
                registrar();
            }
        });

        btnVolverMenu.addActionListener(e -> {
            txtUsuario.setText("");
            txtPassword.setText("");
            cambiarVista("MENU");
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private void cambiarVista(String nombreVista) {
        cardLayout.show(panelCentro, nombreVista);
    }

    private JLabel crearLabelFormulario(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Serif", Font.BOLD, 12));
        lbl.setForeground(COLOR_DORADO);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    private JTextField crearTextField() {
        JTextField tf = new JTextField();
        estilizarCampoTexto(tf);
        return tf;
    }

    private void estilizarCampoTexto(JTextField tf) {
        tf.setMaximumSize(new Dimension(320, 35));
        tf.setPreferredSize(new Dimension(320, 35));
        tf.setBackground(new Color(15, 12, 18));
        tf.setForeground(COLOR_TEXTO);
        tf.setCaretColor(COLOR_DORADO);
        tf.setFont(new Font("Consolas", Font.PLAIN, 14));
        if (tf instanceof JPasswordField) {
            ((JPasswordField) tf).setEchoChar('•');
        } else {
            ((JTextField) tf).setHorizontalAlignment(JTextField.CENTER);
        }
        tf.setBorder(BorderFactory.createLineBorder(new Color(80, 70, 60), 1));
    }

    private JButton crearBotonGotico(String texto, Color bg) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(320, 40));
        btn.setPreferredSize(new Dimension(320, 40));
        btn.setFont(new Font("Serif", Font.BOLD, 13));
        btn.setForeground(COLOR_DORADO);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void ingresar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (GestorUsuarios.iniciarSesion(user, pass)) {
            new MenuPrincipal().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas o la cuenta está desactivada.", "Error de Acceso", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (pass.length() != 5) {
            JOptionPane.showMessageDialog(this, "La contraseña DEBE contener exactamente 5 caracteres.", "Regla de Seguridad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (GestorUsuarios.registrarUsuario(user, pass)) {
            JOptionPane.showMessageDialog(this, "¡Cuenta creada con éxito! Ya puedes iniciar sesión.");
            txtUsuario.setText("");
            txtPassword.setText("");
            // ✅ Regresa al menú principal sin lanzar ClassCastException
            cambiarVista("MENU"); 
        } else {
            JOptionPane.showMessageDialog(this, "El nombre de usuario ya está ocupado.", "Error de Registro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
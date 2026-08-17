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
import java.util.ArrayList;
public class GestorUsuarios {
    private static Jugador[] usuarios = new Jugador[100];
    private static int cantidadUsuarios = 0;
    private static Jugador usuarioLogueado = null;

    // Arreglo para el historial de partidas
    private static String[] historialPartidas = new String[200];
    private static int cantidadHistorial = 0;

    // Método para verificar si existe al menos una cuenta creada
    public static boolean hayCuentasRegistradas() {
        return cantidadUsuarios > 0;
    }

    // Método para registrar usuario
    public static boolean registrarUsuario(String username, String password) {
        if (buscarUsuario(username) != null) {
            return false; // El usuario ya existe
        }
        if (password.length() != 5) {
            return false; // La contraseña DEBE ser de exactamente 5 caracteres
        }
        if (cantidadUsuarios < usuarios.length) {
            usuarios[cantidadUsuarios++] = new Jugador(username, password);
            return true;
        }
        return false;
    }

    // Buscar usuario por nombre
    public static Jugador buscarUsuario(String username) {
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].getUsername().equalsIgnoreCase(username)) {
                return usuarios[i];
            }
        }
        return null;
    }

    // Iniciar Sesión
    public static boolean iniciarSesion(String username, String password) {
        Jugador u = buscarUsuario(username);
        if (u != null && u.isActivo() && u.getPassword().equals(password)) {
            usuarioLogueado = u;
            return true;
        }
        return false;
    }

    public static Jugador getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void cerrarSesion() {
        usuarioLogueado = null;
    }

    // Guardar resultado de una partida
    public static void agregarHistorial(String logPartida) {
        if (cantidadHistorial < historialPartidas.length) {
            historialPartidas[cantidadHistorial++] = logPartida;
        }
    }
    public static void registrarResultadoBatalla(String j1, String j2, int doradasTomadas, int rojasTomadas, String usernameGanador) {
        String log = j1 + " vs " + j2 + " ( " + doradasTomadas + "-" + rojasTomadas + " )";
        agregarHistorial(log);

        // Sumar 3 puntos al ganador para el Ranking
        Jugador ganador = buscarUsuario(usernameGanador);
        if (ganador != null) {
            ganador.agregarPuntos(3);
        }
    }
    public static String[] getHistorialUsuario(String username) {
        if (username == null || username.trim().isEmpty()) {
            return new String[0];
        }

        String buscado = username.trim().toLowerCase();
        int conteo = 0;
        for (int i = 0; i < cantidadHistorial; i++) {
            if (historialPartidas[i] != null && historialPartidas[i].toLowerCase().contains(buscado)) {
                conteo++;
            }
        }

        String[] resultado = new String[conteo];
        int idx = 0;
        for (int i = 0; i < cantidadHistorial; i++) {
            if (historialPartidas[i] != null && historialPartidas[i].toLowerCase().contains(buscado)) {
                resultado[idx++] = historialPartidas[i];
            }
        }
        return resultado;
    }
    
    public static ArrayList<Jugador> getUsuarios() {
        ArrayList<Jugador> listaUsuarios = new ArrayList<>();
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i] != null) {
                listaUsuarios.add(usuarios[i]);
            }
        }
        return listaUsuarios;
    }
    // Obtener arreglo de ranking ordenado de mayor a menor punto
    public static Jugador[] getRanking() {
        int activos = 0;
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].isActivo()) activos++;
        }

        Jugador[] ranking = new Jugador[activos];
        int idx = 0;
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].isActivo()) {
                ranking[idx++] = usuarios[i];
            }
        }

        for (int i = 0; i < ranking.length - 1; i++) {
            for (int j = 0; j < ranking.length - 1 - i; j++) {
                if (ranking[j].getPuntos() < ranking[j + 1].getPuntos()) {
                    Jugador aux = ranking[j];
                    ranking[j] = ranking[j + 1];
                    ranking[j + 1] = aux;
                }
            }
        }
        return ranking;
    }

}

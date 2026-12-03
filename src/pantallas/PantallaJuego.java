/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pantallas;

/**
 *
 * @author USER
 */

import Main.VentanaPrincipal;
import audio.Efecto;
import componentes.BotonImagen;
import componentes.MensajeFlotante;
import componentes.PanelTablero;
import componentes.RecursosImagenes;
import dialogos.DialogoPausa;
import dialogos.DialogoResultado;
import hilos.ColaSincronizada;
import hilos.Evento;
import hilos.HiloControlado;
import hilos.HiloGuardado;
import hilos.HiloLogica;
import hilos.HiloTemporizador;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import juego.Juego;
import juego.JuegoFlowFree;
import juego.Partida;
import juego.Puntaje;
import niveles.Universo;
import usuarios.Preferencias;
import usuarios.RegistroHistorial;
import usuarios.Usuario;

public class PantallaJuego extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_JUEGO;
    private static final int TABLERO_Y = 322;
    private static final int TABLERO_LADO = 390;
    private static final int AVATAR_TAMANO = 64;
    private static final long INTERVALO_GUARDADO = 15000;
    private static final long ESPERA_HILOS = 500;

    private final PanelTablero panelTablero;
    private final BotonImagen botonPausa;
    private final BotonImagen botonIdioma;
    private final BotonImagen botonDeshacer;

    private Partida partida;
    private JuegoFlowFree juego;
    private int nivel;
    private boolean resultadoRegistrado;
    private int caminosCompletos;
    private DialogoResultado dialogoPendiente;
    private ColaSincronizada<Evento> cola;
    private HiloLogica hiloLogica;
    private HiloTemporizador hiloTemporizador;
    private HiloGuardado hiloGuardado;

    public PantallaJuego(VentanaPrincipal ventana) {
        super(ventana, "menu");
        panelTablero = new PanelTablero();
        botonPausa = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarSimboloPausa((Graphics2D) g, getWidth(), getHeight());
            }
        };
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonDeshacer = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonDeshacer.setFont(RecursosImagenes.getFuenteSubtitulo(18f));

        agregar(botonPausa, 16, 48, 56, 44);
        agregar(botonIdioma, 344, 48, 70, 44);
        agregar(panelTablero, 20, TABLERO_Y, TABLERO_LADO, TABLERO_LADO);
        agregar(botonDeshacer, 105, 740, 220, 56);

        botonPausa.addActionListener(e -> abrirPausa());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));
        botonDeshacer.addActionListener(e -> deshacer());
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    public void prepararNivel(Partida partida, int nivel, JuegoFlowFree juego) {
        detenerHilos();
        this.partida = partida;
        this.nivel = nivel;
        this.juego = juego;
        resultadoRegistrado = false;
        dialogoPendiente = null;
        setFondo(Universo.deNivel(nivel).getFondo());
        boolean continuar = partida.tieneProgreso() && partida.getNivelEnCurso() == nivel;
        if (continuar) {
            juego.continuar(partida.getCaminosEnCurso(), partida.getSegundosEnCurso(), partida.getFallosEnCurso());
        } else {
            partida.iniciarNivel(nivel);
            juego.iniciar();
        }
        panelTablero.setJuego(juego);
        caminosCompletos = juego.getCaminosCompletos();
        ventana.guardarPartida(partida);
        if (estaActiva()) {
            ventana.getGestorSonido().reproducirNivel(nivel);
        }
        if (continuar) {
            ventana.mostrarMensaje(ventana.texto("Sigues donde lo dejaste", "Picking up where you left off"),
                    MensajeFlotante.Tipo.INFO);
        }
        if (!revisarFin() && estaActiva()) {
            iniciarHilos();
        }
        actualizarTextos();
    }

    @Override
    protected boolean usaMusicaDeMenu() {
        return false;
    }

    @Override
    protected void alMostrar() {
        ventana.getGestorSonido().reproducirNivel(nivel);
        if (hiloLogica == null && juego != null && !juego.estaTerminado()) {
            iniciarHilos();
        }
        if (dialogoPendiente != null) {
            DialogoResultado dialogo = dialogoPendiente;
            dialogoPendiente = null;
            SwingUtilities.invokeLater(() -> abrirResultado(dialogo));
        }
    }

    @Override
    protected void alOcultar() {
        detenerHilos();
        if (juego != null && !juego.estaTerminado()) {
            juego.pausar();
            guardarProgreso();
        }
    }

    @Override
    public void liberarRecursos() {
        detenerHilos();
    }

    private void iniciarHilos() {
        detenerHilos();
        if (juego == null || juego.estaTerminado()) {
            return;
        }
        final Partida partidaHilo = partida;
        final int nivelHilo = nivel;
        final JuegoFlowFree juegoHilo = juego;
        cola = new ColaSincronizada<>();
        hiloLogica = new HiloLogica(juegoHilo, cola, this::alProcesar);
        hiloTemporizador = new HiloTemporizador(cola);
        hiloGuardado = new HiloGuardado(() -> guardarEnSegundoPlano(partidaHilo, nivelHilo, juegoHilo), INTERVALO_GUARDADO);
        panelTablero.setCola(cola);
        hiloLogica.start();
        hiloTemporizador.start();
        hiloGuardado.start();
        if (juego.getEstado() == Juego.Estado.PAUSADO) {
            hiloTemporizador.pausar();
            hiloGuardado.pausar();
        }
    }

    private void detenerHilos() {
        panelTablero.setCola(null);
        if (cola != null) {
            cola.cerrar();
        }
        detener(hiloTemporizador);
        detener(hiloGuardado);
        detener(hiloLogica);
        cola = null;
        hiloLogica = null;
        hiloTemporizador = null;
        hiloGuardado = null;
    }

    private void detener(HiloControlado hilo) {
        if (hilo != null) {
            hilo.detenerYEsperar(ESPERA_HILOS);
        }
    }

    private void enviar(Evento.Tipo tipo) {
        if (cola != null) {
            cola.encolar(new Evento(tipo));
        }
    }

    private void guardarEnSegundoPlano(Partida partidaHilo, int nivelHilo, JuegoFlowFree juegoHilo) {
        int[][][] caminos;
        int segundos;
        int fallos;
        int vidas;
        synchronized (juegoHilo) {
            if (juegoHilo.estaTerminado()) {
                return;
            }
            caminos = juegoHilo.getCaminosGuardables();
            segundos = juegoHilo.getSegundosTranscurridos();
            fallos = juegoHilo.getFallos();
            vidas = juegoHilo.getVidasRestantes();
        }
        partidaHilo.guardarProgreso(nivelHilo, caminos, segundos, fallos, vidas);
        ventana.guardarPartida(partidaHilo);
    }

    private void alProcesar(Evento evento, boolean huboFallo) {
        if (huboFallo) {
            panelTablero.marcarFallo();
            ventana.getGestorSonido().reproducir(Efecto.FALLO);
        }
        int completos = juego.getCaminosCompletos();
        if (completos > caminosCompletos && juego.getEstado() != Juego.Estado.GANADO) {
            ventana.getGestorSonido().reproducir(Efecto.ACIERTO);
        }
        caminosCompletos = completos;
        if (revisarFin()) {
            return;
        }
        if (evento.cambiaElTablero() && hiloGuardado != null) {
            hiloGuardado.pedirGuardado();
        }
        actualizarTextos();
    }

    @Override
    public void actualizarTextos() {
        boolean terminado = juego != null && juego.estaTerminado();
        botonPausa.setToolTipText(ventana.texto("Pausa", "Pause"));
        botonPausa.setVisible(!terminado);
        botonIdioma.setText(ventana.texto("EN", "ES"));
        botonDeshacer.setText(ventana.texto("Deshacer", "Undo"));
        botonDeshacer.setVisible(!terminado);
        botonDeshacer.setEnabled(juego != null && juego.puedeDeshacer());
        if (terminado) {
            mostrarResultado();
        }
        repintar();
    }

    private void abrirPausa() {
        if (juego == null || juego.estaTerminado()) {
            return;
        }
        enviar(Evento.Tipo.PAUSAR);
        pausar(hiloTemporizador);
        pausar(hiloGuardado);
        DialogoPausa.Opcion opcion = new DialogoPausa(ventana).mostrar();
        switch (opcion) {
            case REINICIAR:
                reiniciar();
                break;
            case SALIR:
                salir();
                break;
            default:
                enviar(Evento.Tipo.REANUDAR);
                reanudar(hiloTemporizador);
                reanudar(hiloGuardado);
                break;
        }
    }

    private void pausar(HiloControlado hilo) {
        if (hilo != null) {
            hilo.pausar();
        }
    }

    private void reanudar(HiloControlado hilo) {
        if (hilo != null) {
            hilo.reanudar();
        }
    }

    private void deshacer() {
        enviar(Evento.Tipo.DESHACER);
    }

    private void reiniciar() {
        if (juego == null) {
            return;
        }
        detenerHilos();
        if (!juego.estaTerminado()) {
            partida.sumarTiempo(juego.getSegundosTranscurridos());
        }
        partida.limpiarProgreso();
        partida.iniciarNivel(nivel);
        juego.reiniciar();
        resultadoRegistrado = false;
        caminosCompletos = 0;
        panelTablero.setJuego(juego);
        ventana.guardarPartida(partida);
        iniciarHilos();
        actualizarTextos();
    }

    private void salir() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(ventana.getNavegacion().estaRegistrada(VentanaPrincipal.PANTALLA_MAPA)
                    ? VentanaPrincipal.PANTALLA_MAPA : VentanaPrincipal.PANTALLA_PARTIDAS);
        }
    }

    private void guardarProgreso() {
        if (partida == null || juego == null || juego.estaTerminado()) {
            return;
        }
        partida.guardarProgreso(nivel, juego.getCaminosGuardables(), juego.getSegundosTranscurridos(), juego.getFallos(),
                juego.getVidasRestantes());
        ventana.guardarPartida(partida);
    }

    private boolean revisarFin() {
        if (juego == null || !juego.estaTerminado() || resultadoRegistrado) {
            return juego != null && juego.estaTerminado();
        }
        resultadoRegistrado = true;
        detenerHilos();
        partida.sumarTiempo(juego.getSegundosTranscurridos());
        DialogoResultado dialogo;
        if (juego.getEstado() == Juego.Estado.GANADO) {
            Puntaje puntaje = juego.getPuntaje();
            int recordAnterior = partida.getMejorPuntaje(nivel);
            boolean haySiguiente = nivel < Partida.TOTAL_NIVELES;
            boolean yaAbierto = !haySiguiente || partida.estaDesbloqueado(nivel + 1);
            partida.registrarVictoria(nivel, puntaje);
            registrarHistorial(RegistroHistorial.victoria(nivel, partida.getNumero(), puntaje.getPuntos(),
                    puntaje.getEstrellas(), puntaje.getSegundosUsados(), puntaje.getFallos(), juego.getMovimientos()));
            ventana.getGestorSonido().reproducir(Efecto.VICTORIA);
            ventana.mostrarMensaje(ventana.texto("¡Nivel " + nivel + " completado!", "Level " + nivel + " complete!"),
                    MensajeFlotante.Tipo.EXITO);
            if (!yaAbierto) {
                ventana.mostrarMensaje(ventana.texto("¡Nivel " + (nivel + 1) + " desbloqueado!", "Level " + (nivel + 1) + " unlocked!"),
                        MensajeFlotante.Tipo.INFO);
            }
            boolean nuevoRecord = recordAnterior > 0 && puntaje.getPuntos() > recordAnterior;
            dialogo = DialogoResultado.ganado(ventana, nivel, puntaje, juego.getMovimientos(), nuevoRecord,
                    haySiguiente, partida.getEstrellasTotales(), partida.getPuntajeTotal());
        } else {
            partida.registrarDerrota(nivel);
            ventana.mostrarMensaje(ventana.texto("Nivel perdido", "Level lost"), MensajeFlotante.Tipo.ERROR);
            boolean porTiempo = juego.getTiempoLimite() > 0 && juego.getSegundosRestantes() == 0;
            registrarHistorial(RegistroHistorial.derrota(nivel, partida.getNumero(), porTiempo,
                    juego.getSegundosTranscurridos(), juego.getFallos(), juego.getMovimientos()));
            dialogo = DialogoResultado.perdido(ventana, nivel, porTiempo, juego.getSegundosTranscurridos(),
                    juego.getFallos(), juego.getMovimientos());
        }
        ventana.guardarPartida(partida);
        actualizarTextos();
        SwingUtilities.invokeLater(() -> abrirResultado(dialogo));
        return true;
    }

    private void registrarHistorial(RegistroHistorial registro) {
        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        if (usuario == null) {
            return;
        }
        usuario.getEstadisticas().registrar(registro);
        ventana.getGestorUsuarios().guardarUsuarioActual();
    }

    private void abrirResultado(DialogoResultado dialogo) {
        if (!estaActiva()) {
            dialogoPendiente = dialogo;
            return;
        }
        switch (dialogo.mostrar()) {
            case SIGUIENTE:
                ventana.jugarNivel(nivel + 1);
                break;
            case REPETIR:
                reiniciar();
                break;
            default:
                salir();
                break;
        }
    }

    private void mostrarResultado() {
        if (juego.getEstado() == Juego.Estado.GANADO) {
            Puntaje puntaje = juego.getPuntaje();
            panelTablero.mostrarMensaje(ventana.texto("¡Completado!", "Complete!"),
                    puntaje.getPuntos() + ventana.texto(" puntos", " points") + "  ·  "
                    + formatearTiempo(puntaje.getSegundosUsados()), puntaje.getEstrellas());
        } else {
            boolean porTiempo = juego.getTiempoLimite() > 0 && juego.getSegundosRestantes() == 0;
            panelTablero.mostrarMensaje(ventana.texto("Nivel perdido", "Level lost"),
                    porTiempo ? ventana.texto("Se acabó el tiempo", "Time is up")
                            : ventana.texto("Te quedaste sin vidas", "You ran out of lives"), -1);
        }
    }

    private int getPuntajeEnVivo() {
        if (juego.getPuntaje() != null) {
            return juego.getPuntaje().getPuntos();
        }
        if (juego.getEstado() == Juego.Estado.PERDIDO) {
            return 0;
        }
        return new Puntaje(juego.getSegundosTranscurridos(), juego.getTiempoLimite(), juego.getFallos(),
                juego.getMovimientos(), juego.getTablero().getCantidadColores()).getPuntos();
    }

    private void dibujarSimboloPausa(Graphics2D g, int ancho, int alto) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(RecursosImagenes.DORADO_CLARO);
        int barraAncho = 6;
        int barraAlto = 18;
        int separacion = 6;
        int x = (ancho - barraAncho * 2 - separacion) / 2;
        int y = (alto - barraAlto) / 2;
        g2.fillRoundRect(x, y, barraAncho, barraAlto, 3, 3);
        g2.fillRoundRect(x + barraAncho + separacion, y, barraAncho, barraAlto, 3, 3);
        g2.dispose();
    }

    private String formatearTiempo(int segundos) {
        return (segundos / 60) + ":" + String.format("%02d", segundos % 60);
    }

    private void dibujarAvatar(Graphics2D g, Usuario usuario, int x, int y) {
        Shape circulo = new Ellipse2D.Double(x, y, AVATAR_TAMANO, AVATAR_TAMANO);
        g.setColor(RecursosImagenes.MORADO);
        g.fill(circulo);
        BufferedImage avatar = ventana.getImagenAvatar(usuario);
        if (avatar != null) {
            Shape antes = g.getClip();
            g.clip(circulo);
            g.drawImage(avatar, x, y, AVATAR_TAMANO, AVATAR_TAMANO, null);
            g.setClip(antes);
        } else {
            String inicial = usuario.getNombreCompleto().substring(0, 1).toUpperCase();
            g.setFont(RecursosImagenes.getFuenteTitulo(28f));
            g.setColor(RecursosImagenes.DORADO);
            int ancho = g.getFontMetrics().stringWidth(inicial);
            g.drawString(inicial, x + (AVATAR_TAMANO - ancho) / 2, y + AVATAR_TAMANO / 2 + 10);
        }
        g.setStroke(new BasicStroke(3f));
        g.setColor(RecursosImagenes.DORADO);
        g.draw(circulo);
    }

    private void dibujarVidas(Graphics2D g, int x) {
        int y = 248;
        int vidas = juego.getVidasRestantes();
        boolean alerta = juego.tieneVidas() && vidas <= 1;
        g.setColor(new Color(20, 13, 44, 200));
        g.fillRoundRect(x, y, 122, 60, 22, 22);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(alerta ? RecursosImagenes.ERROR : new Color(201, 151, 63, 150));
        g.drawRoundRect(x, y, 122, 60, 22, 22);
        int fallos = juego.getFallos();
        String titulo = ventana.texto("Vidas", "Lives") + " · " + fallos
                + (fallos == 1 ? ventana.texto(" fallo", " mistake") : ventana.texto(" fallos", " mistakes"));
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(titulo, x + (122 - g.getFontMetrics().stringWidth(titulo)) / 2, y + 22);
        if (!juego.tieneVidas()) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            g.setColor(RecursosImagenes.DORADO_CLARO);
            String infinito = "∞";
            g.drawString(infinito, x + (122 - g.getFontMetrics().stringWidth(infinito)) / 2, y + 51);
            return;
        }
        int maximas = juego.getVidasMaximas();
        int tamano = 18;
        int separacion = 6;
        int inicio = x + (122 - (maximas * tamano + (maximas - 1) * separacion)) / 2;
        for (int i = 0; i < maximas; i++) {
            Shape corazon = crearCorazon(inicio + i * (tamano + separacion) + tamano / 2.0, y + 40, tamano / 2.0);
            if (i < vidas) {
                g.setColor(RecursosImagenes.ERROR);
                g.fill(corazon);
            } else {
                g.setStroke(new BasicStroke(1.5f));
                g.setColor(new Color(203, 187, 232, 110));
                g.draw(corazon);
            }
        }
    }

    private Shape crearCorazon(double cx, double cy, double r) {
        Path2D.Double corazon = new Path2D.Double();
        corazon.moveTo(cx, cy + r);
        corazon.curveTo(cx - r * 1.9, cy - r * 0.1, cx - r * 0.8, cy - r * 1.4, cx, cy - r * 0.45);
        corazon.curveTo(cx + r * 0.8, cy - r * 1.4, cx + r * 1.9, cy - r * 0.1, cx, cy + r);
        corazon.closePath();
        return corazon;
    }

    private void dibujarDato(Graphics2D g, int x, String titulo, String valor, boolean alerta) {
        int y = 248;
        g.setColor(new Color(20, 13, 44, 200));
        g.fillRoundRect(x, y, 122, 60, 22, 22);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(alerta ? RecursosImagenes.ERROR : new Color(201, 151, 63, 150));
        g.drawRoundRect(x, y, 122, 60, 22, 22);
        g.setFont(RecursosImagenes.getFuenteTexto(13f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(titulo, x + (122 - g.getFontMetrics().stringWidth(titulo)) / 2, y + 22);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(22f));
        g.setColor(alerta ? RecursosImagenes.ERROR : RecursosImagenes.DORADO_CLARO);
        g.drawString(valor, x + (122 - g.getFontMetrics().stringWidth(valor)) / 2, y + 48);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        if (juego == null) {
            return;
        }
        int ancho = getAncho();
        dibujarTitulo(g, ventana.texto("Nivel ", "Level ") + nivel, 100, 36f);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, Universo.deNivel(nivel).getNombre() + "  ·  " + juego.getTablero().getTamano() + "x" + juego.getTablero().getTamano(), 126);

        g.setColor(new Color(20, 13, 44, 200));
        g.fillRoundRect(20, 144, ancho - 40, 92, 26, 26);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 150));
        g.drawRoundRect(20, 144, ancho - 40, 92, 26, 26);

        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        if (usuario != null) {
            dibujarAvatar(g, usuario, 34, 158);
            g.setFont(RecursosImagenes.getFuenteSubtitulo(19f));
            g.setColor(RecursosImagenes.DORADO_CLARO);
            g.drawString(usuario.getNombreCompleto(), 112, 184);
        }
        if (partida != null) {
            g.setFont(RecursosImagenes.getFuenteTexto(14f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            String nombrePartida = partida.getNombre();
            if (g.getFontMetrics().stringWidth(nombrePartida) > 120) {
                while (nombrePartida.length() > 1 && g.getFontMetrics().stringWidth(nombrePartida + "…") > 120) {
                    nombrePartida = nombrePartida.substring(0, nombrePartida.length() - 1);
                }
                nombrePartida = nombrePartida + "…";
            }
            g.drawString(nombrePartida, 112, 206);
        }
        int porcentaje = juego.getPorcentajeCompletado();
        g.setColor(new Color(203, 187, 232, 50));
        g.fillRoundRect(112, 216, ancho - 112 - 36, 8, 8, 8);
        g.setColor(RecursosImagenes.DORADO);
        g.fillRoundRect(112, 216, (ancho - 112 - 36) * porcentaje / 100, 8, 8, 8);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        String textoPorcentaje = porcentaje + "%";
        int xPorcentaje = ancho - 36 - g.getFontMetrics().stringWidth(textoPorcentaje);
        g.drawString(textoPorcentaje, xPorcentaje, 206);
        int movimientos = juego.getMovimientos();
        String textoMovimientos = movimientos + (movimientos == 1
                ? ventana.texto(" movimiento", " move") : ventana.texto(" movimientos", " moves")) + "  ·  ";
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(textoMovimientos, xPorcentaje - g.getFontMetrics().stringWidth(textoMovimientos), 206);

        boolean conLimite = juego.getTiempoLimite() > 0;
        int segundos = conLimite ? juego.getSegundosRestantes() : juego.getSegundosTranscurridos();
        dibujarDato(g, 20, conLimite ? ventana.texto("Te quedan", "Time left") : ventana.texto("Tiempo", "Time"),
                formatearTiempo(segundos), conLimite && segundos <= 15);
        dibujarVidas(g, 154);
        dibujarDato(g, 288, ventana.texto("Puntaje", "Score"), String.valueOf(getPuntajeEnVivo()), false);
    }
}
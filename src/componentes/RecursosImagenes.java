/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package componentes;

/**
 *
 * @author USER
 */

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.imageio.ImageIO;

public class RecursosImagenes {

    public static final Color DORADO = new Color(245, 201, 90);
    public static final Color DORADO_CLARO = new Color(255, 240, 184);
    public static final Color DORADO_OSCURO = new Color(201, 151, 63);
    public static final Color MORADO_OSCURO = new Color(20, 13, 44);
    public static final Color MORADO = new Color(42, 29, 82);
    public static final Color MORADO_CLARO = new Color(74, 53, 150);
    public static final Color TEXTO = new Color(246, 234, 208);
    public static final Color TEXTO_SUAVE = new Color(203, 187, 232);
    public static final Color ERROR = new Color(255, 122, 122);
    public static final Color EXITO = new Color(143, 217, 154);

    private static final String CARPETA = "/recursos/";
    private static final String[] EXTENSIONES = {".png", ".jpg"};

    private static final Map<String, BufferedImage> imagenes = new HashMap<>();
    private static final Set<String> faltantes = new HashSet<>();
    private static final Map<String, BufferedImage> fondos = new HashMap<>();
    private static final Map<String, Font> fuentes = new HashMap<>();

    private RecursosImagenes() {
    }

    public static synchronized BufferedImage getImagen(String ruta) {
        if (imagenes.containsKey(ruta)) {
            return imagenes.get(ruta);
        }
        if (faltantes.contains(ruta)) {
            return null;
        }
        BufferedImage imagen = cargar(ruta);
        if (imagen == null) {
            faltantes.add(ruta);
        } else {
            imagenes.put(ruta, imagen);
        }
        return imagen;
    }

    private static BufferedImage cargar(String ruta) {
        for (String extension : EXTENSIONES) {
            URL url = RecursosImagenes.class.getResource(CARPETA + ruta + extension);
            if (url == null) {
                continue;
            }
            try {
                BufferedImage imagen = ImageIO.read(url);
                if (imagen != null) {
                    return imagen;
                }
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    public static synchronized BufferedImage getFondo(String nombre, int ancho, int alto) {
        if (ancho <= 0 || alto <= 0) {
            return null;
        }
        String clave = nombre + "_" + ancho + "x" + alto;
        BufferedImage fondo = fondos.get(clave);
        if (fondo == null) {
            BufferedImage original = getImagen("fondos/" + nombre);
            fondo = original != null ? cubrir(original, ancho, alto) : generarFondo(nombre, ancho, alto);
            fondos.put(clave, fondo);
        }
        return fondo;
    }

    private static BufferedImage cubrir(BufferedImage original, int ancho, int alto) {
        double escala = Math.max((double) ancho / original.getWidth(), (double) alto / original.getHeight());
        int nuevoAncho = (int) Math.ceil(original.getWidth() * escala);
        int nuevoAlto = (int) Math.ceil(original.getHeight() * escala);
        BufferedImage resultado = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resultado.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(original, (ancho - nuevoAncho) / 2, (alto - nuevoAlto) / 2, nuevoAncho, nuevoAlto, null);
        g.dispose();
        return resultado;
    }

    private static BufferedImage generarFondo(String nombre, int ancho, int alto) {
        Color arriba;
        Color abajo;
        Color puntos;
        switch (nombre) {
            case "narnia":
                arriba = new Color(111, 147, 184);
                abajo = new Color(232, 243, 251);
                puntos = Color.WHITE;
                break;
            case "hogwarts":
                arriba = new Color(26, 22, 80);
                abajo = new Color(61, 42, 120);
                puntos = new Color(255, 243, 201);
                break;
            case "starwars":
                arriba = new Color(5, 6, 26);
                abajo = new Color(26, 22, 80);
                puntos = Color.WHITE;
                break;
            default:
                arriba = new Color(28, 20, 56);
                abajo = new Color(18, 12, 38);
                puntos = DORADO_CLARO;
                break;
        }
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, arriba, 0, alto, abajo));
        g.fillRect(0, 0, ancho, alto);
        Random azar = new Random(nombre.hashCode());
        for (int i = 0; i < 70; i++) {
            int tamano = 1 + azar.nextInt(3);
            g.setColor(new Color(puntos.getRed(), puntos.getGreen(), puntos.getBlue(), 60 + azar.nextInt(150)));
            g.fillOval(azar.nextInt(ancho), azar.nextInt(alto), tamano, tamano);
        }
        g.dispose();
        return imagen;
    }

    public static void pintarCaja(Graphics2D g, int ancho, int alto, boolean enfocada) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(20, 13, 44, 220));
        g.fillRoundRect(0, 0, ancho - 1, alto - 1, 28, 28);
        g.setStroke(new BasicStroke(2f));
        g.setColor(enfocada ? DORADO : DORADO_OSCURO);
        g.drawRoundRect(1, 1, ancho - 3, alto - 3, 26, 26);
    }

    public static BufferedImage getAvatar(String id) {
        return getImagen("avatares/" + id);
    }

    public static BufferedImage getObstaculo(String id) {
        return getImagen("obstaculos/" + id);
    }

    public static Font getFuenteTitulo(float tamano) {
        return getFuente("fuentes/CinzelDecorative-Bold.ttf", Font.SERIF, Font.BOLD, tamano);
    }

    public static Font getFuenteSubtitulo(float tamano) {
        return getFuente("fuentes/Cinzel-SemiBold.ttf", Font.SERIF, Font.BOLD, tamano);
    }

    public static Font getFuenteTexto(float tamano) {
        return getFuente("fuentes/Nunito-Regular.ttf", Font.SANS_SERIF, Font.PLAIN, tamano);
    }

    private static synchronized Font getFuente(String ruta, String respaldo, int estilo, float tamano) {
        Font base = fuentes.get(ruta);
        if (base == null) {
            base = cargarFuente(ruta);
            if (base == null) {
                base = new Font(respaldo, estilo, 12);
            }
            fuentes.put(ruta, base);
        }
        return base.deriveFont(tamano);
    }

    private static Font cargarFuente(String ruta) {
        try (InputStream entrada = RecursosImagenes.class.getResourceAsStream(CARPETA + ruta)) {
            if (entrada == null) {
                return null;
            }
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (IOException | FontFormatException e) {
            return null;
        }
    }

    public static synchronized void liberar() {
        imagenes.clear();
        faltantes.clear();
        fondos.clear();
    }
}
package cl.duoc.orfebreria.model;

import java.util.List;
import java.util.Locale;

/**
 * Representa una joya de tipo anillo con talla y tipo de engaste.
 */
public class Anillo extends Joya implements ICertificable {

    public static final String TIPO = "Anillo";
    public static final String SIN_PIEDRA = "Sin piedra";
    public static final List<String> ENGASTES = List.of(SIN_PIEDRA, "Solitario", "Pavé", "Bisel");
    public static final int TALLA_MINIMA = 4;
    public static final int TALLA_MAXIMA = 15;
    public static final int CAPACIDAD_MAXIMA = 15;
    private static final double COSTO_BASE = 25000;
    private static final double COSTO_POR_GRAMO = 3000;
    private static final double RECARGO_ENGASTE = 15000;

    private int talla;
    private String tipoEngaste;



    public Anillo(String codigo, Cliente cliente, String materialBase, double pesoGramos,
                  int talla, String tipoEngaste) {
        super(codigo, cliente, materialBase, pesoGramos);
        setTalla(talla);
        setTipoEngaste(tipoEngaste);
    }

    public int getTalla() {
        return talla;
    }



    public void setTalla(int talla) {
        if (talla < TALLA_MINIMA || talla > TALLA_MAXIMA) {
            throw new IllegalArgumentException("La talla del anillo debe estar entre 4 y 15.");
        }
        this.talla = talla;
    }



    public String getTipoEngaste() {
        return tipoEngaste;
    }

    public void setTipoEngaste(String tipoEngaste) {
        if (tipoEngaste == null || !ENGASTES.contains(tipoEngaste)) {
            throw new IllegalArgumentException("Selecciona un tipo de engaste válido (Sin piedra, Solitario, Pavé o Bisel).");
        }
        this.tipoEngaste = tipoEngaste;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Talla " + talla + ", engaste " + tipoEngaste.toLowerCase();
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = COSTO_BASE + COSTO_POR_GRAMO * getPesoGramos();
        if (!SIN_PIEDRA.equals(tipoEngaste)) {
            costo += RECARGO_ENGASTE;
        }
        return costo;
    }

    @Override
    public String generarCertificadoAutenticidad() {
        return String.format(Locale.forLanguageTag("es-CL"),
                "CERTIFICADO DE AUTENTICIDAD\nCódigo: %s\nPieza: Anillo talla %d, engaste %s\nMaterial: %s\nPeso verificado: %.1f gr",
                getCodigo(), talla, tipoEngaste, getMaterialBase(), getPesoGramos());
    }
}

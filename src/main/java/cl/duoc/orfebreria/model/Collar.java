package cl.duoc.orfebreria.model;

import java.util.List;
import java.util.Locale;

public class Collar extends Joya implements ICertificable {

    public static final String TIPO = "Collar";
    public static final List<String> CIERRES = List.of("Mosquetón", "Reasa", "Caja", "Imán");
    public static final int LARGO_MINIMO = 35;
    public static final int LARGO_MAXIMO = 90;
    public static final int LARGO_RECARGO = 60;
    public static final int CAPACIDAD_MAXIMA = 10;
    private static final double COSTO_BASE = 30000;
    private static final double COSTO_POR_GRAMO = 2500;
    private static final double RECARGO_LARGO = 8000;

    private int largoCm;
    private String tipoCierre;



    public Collar(String codigo, Cliente cliente, String materialBase, double pesoGramos,
                  int largoCm, String tipoCierre) {
        super(codigo, cliente, materialBase, pesoGramos);
        setLargoCm(largoCm);
        setTipoCierre(tipoCierre);
    }

    public int getLargoCm() {
        return largoCm;
    }

    public void setLargoCm(int largoCm) {
        if (largoCm < LARGO_MINIMO || largoCm > LARGO_MAXIMO) {
            throw new IllegalArgumentException("El largo del collar debe estar entre 35 y 90 cm.");
        }
        this.largoCm = largoCm;
    }



    public String getTipoCierre() {
        return tipoCierre;
    }

    public void setTipoCierre(String tipoCierre) {
        if (tipoCierre == null || !CIERRES.contains(tipoCierre)) {
            throw new IllegalArgumentException("Selecciona un tipo de cierre válido (Mosquetón, Reasa, Caja o Imán).");
        }
        this.tipoCierre = tipoCierre;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return largoCm + " cm, cierre " + tipoCierre.toLowerCase();
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = COSTO_BASE + COSTO_POR_GRAMO * getPesoGramos();
        if (largoCm > LARGO_RECARGO) {
            costo += RECARGO_LARGO;
        }
        return costo;
    }

    @Override
    public String generarCertificadoAutenticidad() {
        return String.format(Locale.forLanguageTag("es-CL"),
                "CERTIFICADO DE AUTENTICIDAD\nCódigo: %s\nPieza: Collar de %d cm, cierre %s\nMaterial: %s\nPeso verificado: %.1f gr",
                getCodigo(), largoCm, tipoCierre, getMaterialBase(), getPesoGramos());
    }
}

package cl.duoc.orfebreria.model;

import java.util.List;

public class Reloj extends Joya {

    public static final String TIPO = "Reloj";
    public static final String CUARZO = "Cuarzo";
    public static final List<String> MAQUINARIAS = List.of(CUARZO, "Automático", "Cuerda manual");
    public static final int RESISTENCIA_MINIMA = 0;
    public static final int RESISTENCIA_MAXIMA = 30;
    public static final int RESISTENCIA_RECARGO = 5;
    public static final int CAPACIDAD_MAXIMA = 8;
    private static final double COSTO_BASE = 40000;
    private static final double RECARGO_MAQUINARIA = 10000;
    private static final double RECARGO_RESISTENCIA = 5000;

    private String tipoMaquinaria;
    private int resistenciaAtm;

    public Reloj(String codigo, Cliente cliente, String materialBase, double pesoGramos,
                 String tipoMaquinaria, int resistenciaAtm) {
        super(codigo, cliente, materialBase, pesoGramos);
        setTipoMaquinaria(tipoMaquinaria);
        setResistenciaAtm(resistenciaAtm);
    }



    public String getTipoMaquinaria() {
        return tipoMaquinaria;
    }

    public void setTipoMaquinaria(String tipoMaquinaria) {
        if (tipoMaquinaria == null || !MAQUINARIAS.contains(tipoMaquinaria)) {
            throw new IllegalArgumentException("Selecciona un tipo de maquinaria válido (Cuarzo, Automático o Cuerda manual).");
        }
        this.tipoMaquinaria = tipoMaquinaria;
    }



    public int getResistenciaAtm() {
        return resistenciaAtm;
    }

    public void setResistenciaAtm(int resistenciaAtm) {
        if (resistenciaAtm < RESISTENCIA_MINIMA || resistenciaAtm > RESISTENCIA_MAXIMA) {
            throw new IllegalArgumentException("La resistencia al agua debe estar entre 0 y 30 ATM.");
        }
        this.resistenciaAtm = resistenciaAtm;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Maquinaria " + tipoMaquinaria.toLowerCase() + ", " + resistenciaAtm + " ATM";
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = COSTO_BASE;
        if (!CUARZO.equals(tipoMaquinaria)) {
            costo += RECARGO_MAQUINARIA;
        }
        if (resistenciaAtm > RESISTENCIA_RECARGO) {
            costo += RECARGO_RESISTENCIA;
        }
        return costo;
    }
}

package cl.duoc.orfebreria.model;

import java.util.List;


//Clase Madre
public abstract class Joya {

    public static final String ENTREGADA = "Entregada";
    public static final List<String> MATERIALES = List.of("Oro 18k", "Plata 925", "Platino");
    public static final List<String> ESTADOS = List.of("Recibida", "En taller", "Control de calidad", ENTREGADA);
    public static final double PESO_MINIMO = 0.5;
    public static final double PESO_MAXIMO = 500.0;

    private String codigo;
    private Cliente cliente;
    private String materialBase;
    private double pesoGramos;
    private String estado;

    protected Joya(String codigo, Cliente cliente, String materialBase, double pesoGramos) {
        setCodigo(codigo);
        setCliente(cliente);
        setMaterialBase(materialBase);
        setPesoGramos(pesoGramos);
        this.estado = ESTADOS.get(0);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("JOY-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato JOY- seguido de cuatro dígitos (ej.: JOY-1042).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La joya debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }

    public String getMaterialBase() {
        return materialBase;
    }

    public void setMaterialBase(String materialBase) {
        if (materialBase == null || !MATERIALES.contains(materialBase)) {
            throw new IllegalArgumentException("Selecciona un material base válido (Oro 18k, Plata 925 o Platino).");
        }
        this.materialBase = materialBase;
    }

    public double getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(double pesoGramos) {
        if (Double.isNaN(pesoGramos) || pesoGramos < PESO_MINIMO || pesoGramos > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso debe estar entre 0,5 y 500,0 gramos.");
        }
        this.pesoGramos = pesoGramos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado de la joya no es válido.");
        }
        this.estado = estado;
    }

    public boolean estaEntregada() {
        return ENTREGADA.equals(estado);
    }

    public void avanzarEstado() {
        int posicion = ESTADOS.indexOf(estado);
        if (posicion == ESTADOS.size() - 1) {
            throw new IllegalArgumentException("La joya " + codigo + " ya fue entregada.");
        }
        estado = ESTADOS.get(posicion + 1);
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String criterio = texto.trim().toLowerCase().replace(".", "");
        return codigo.toLowerCase().contains(criterio)
                || cliente.getRut().toLowerCase().contains(criterio)
                || cliente.getNombreCompleto().toLowerCase().contains(criterio);
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract int getCapacidadMaxima();

    public abstract double calcularCostoEstimado();
}

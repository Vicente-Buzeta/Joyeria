package cl.duoc.orfebreria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {

    public static final int MAXIMO_JOYAS = 4;
    public static final int LARGO_MINIMO_NOMBRE = 3;

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Joya> joyas = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public static String validarRut(String rut) {
        if (rut == null) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5.");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 2);
        char digito = limpio.charAt(limpio.length() - 1);
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        if (digito != esperado) {
            throw new IllegalArgumentException("El RUT ingresado no es válido (dígito verificador incorrecto).");
        }
        return limpio;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = validarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < LARGO_MINIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public List<Joya> getJoyas() {
        return Collections.unmodifiableList(joyas);
    }

    public int cantidadJoyas() {
        return joyas.size();
    }

    public void agregarJoya(Joya joya) {
        if (joya != null && !joyas.contains(joya)) {
            joyas.add(joya);
        }
    }

    public void quitarJoya(Joya joya) {
        joyas.removeIf(j -> j.getCodigo().equals(joya.getCodigo()));
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}

package cl.duoc.orfebreria.dao;

import cl.duoc.orfebreria.model.Cliente;
import cl.duoc.orfebreria.model.Joya;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JoyaRepository {

    private final JoyaDAO dao;
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Joya> joyas = new ArrayList<>();

    public JoyaRepository(JoyaDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        List<Cliente> clientesBD = dao.obtenerClientes();
        List<Joya> joyasBD = dao.obtenerJoyas();

        for (Joya joya : joyasBD) {
            Cliente compartido = buscarCliente(clientesBD, joya.getCliente().getRut());
            if (compartido != null) {
                joya.setCliente(compartido);
                compartido.agregarJoya(joya);
            }
        }

        clientes.clear();
        clientes.addAll(clientesBD);
        joyas.clear();
        joyas.addAll(joyasBD);
    }

    public List<Joya> obtenerJoyas() {
        return Collections.unmodifiableList(joyas);
    }

    public List<Cliente> obtenerClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public void registrar(Joya joya) throws PersistenciaException {
        if (buscarPorCodigo(joya.getCodigo()) != null) {
            throw new PersistenciaException("Ya existe una joya registrada con el código " + joya.getCodigo() + ".");
        }
        Cliente existente = buscarCliente(joya.getCliente().getRut());
        if (existente != null) {
            joya.setCliente(existente);
        }
        validarLimites(joya);

        if (existente == null) {
            dao.insertarCliente(joya.getCliente());
            clientes.add(joya.getCliente());
        }
        dao.insertar(joya);
        joyas.add(joya);
        joya.getCliente().agregarJoya(joya);
    }

    public void actualizar(Joya joya) throws PersistenciaException {
        Joya anterior = buscarPorCodigo(joya.getCodigo());
        if (anterior == null) {
            throw new PersistenciaException("La joya " + joya.getCodigo() + " no existe.");
        }
        Cliente existente = buscarCliente(joya.getCliente().getRut());
        if (existente != null) {
            joya.setCliente(existente);
        }
        validarLimites(joya);

        if (existente == null) {
            dao.insertarCliente(joya.getCliente());
            clientes.add(joya.getCliente());
        }
        dao.actualizar(joya);
        anterior.getCliente().quitarJoya(anterior);
        joyas.set(joyas.indexOf(anterior), joya);
        joya.getCliente().agregarJoya(joya);
    }

    public void avanzarEstado(Joya joya) throws PersistenciaException {
        String estadoPrevio = joya.getEstado();
        joya.avanzarEstado();
        try {
            dao.actualizar(joya);
        } catch (PersistenciaException e) {
            joya.setEstado(estadoPrevio);
            throw e;
        }
    }

    public void eliminar(Joya joya) throws PersistenciaException {
        dao.eliminar(joya.getCodigo());
        joya.getCliente().quitarJoya(joya);
        joyas.removeIf(j -> j.getCodigo().equals(joya.getCodigo()));
    }

    public Joya buscarPorCodigo(String codigo) {
        for (Joya joya : joyas) {
            if (joya.getCodigo().equals(codigo)) {
                return joya;
            }
        }
        return null;
    }

    public Cliente buscarCliente(String rut) {
        return buscarCliente(clientes, rut);
    }

    public Cliente buscarCliente(List<Cliente> origen, String rut) {
        for (Cliente cliente : origen) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        return null;
    }

    public int contarNoEntregadas(String tipo) {
        return contarNoEntregadas(tipo, "");
    }

    public int contarNoEntregadas(String tipo, String codigoExcluido) {
        int total = 0;
        for (Joya joya : joyas) {
            if (joya.getTipo().equals(tipo) && !joya.estaEntregada() && !joya.getCodigo().equals(codigoExcluido)) {
                total++;
            }
        }
        return total;
    }

    private void validarLimites(Joya joya) throws PersistenciaException {
        int delCliente = 0;
        for (Joya otra : joya.getCliente().getJoyas()) {
            if (!otra.getCodigo().equals(joya.getCodigo())) {
                delCliente++;
            }
        }
        if (delCliente >= Cliente.MAXIMO_JOYAS) {
            throw new PersistenciaException("El cliente " + joya.getCliente().getNombreCompleto() + " ya tiene "
                    + Cliente.MAXIMO_JOYAS + " joyas asociadas, que es el máximo permitido.");
        }

        if (!joya.estaEntregada()) {
            int capacidad = joya.getCapacidadMaxima();
            if (contarNoEntregadas(joya.getTipo(), joya.getCodigo()) >= capacidad) {
                throw new PersistenciaException("Se alcanzó la capacidad máxima del taller: " + capacidad
                        + " piezas de tipo " + joya.getTipo() + " sin entregar.");
            }
        }
    }
}

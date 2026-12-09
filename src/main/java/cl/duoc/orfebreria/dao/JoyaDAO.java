package cl.duoc.orfebreria.dao;

import cl.duoc.orfebreria.model.Cliente;
import cl.duoc.orfebreria.model.Joya;
import java.util.List;

public interface JoyaDAO {

    List<Cliente> obtenerClientes() throws PersistenciaException;

    void insertarCliente(Cliente cliente) throws PersistenciaException;

    List<Joya> obtenerJoyas() throws PersistenciaException;

    void insertar(Joya joya) throws PersistenciaException;

    void actualizar(Joya joya) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}

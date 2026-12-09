package cl.duoc.orfebreria.dao;

import cl.duoc.orfebreria.conexion.ConexionBD;
import cl.duoc.orfebreria.model.Anillo;
import cl.duoc.orfebreria.model.Cliente;
import cl.duoc.orfebreria.model.Collar;
import cl.duoc.orfebreria.model.Joya;
import cl.duoc.orfebreria.model.Reloj;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class JoyaDAOImpl implements JoyaDAO
{
    private static final int TIPO_ANILLO = 1;
    private static final int TIPO_COLLAR = 2;
    private static final int TIPO_RELOJ = 3;

    private static final String SQL_INSERTAR_JOYA = """
            INSERT INTO joya (id_tipo, rut_cliente, material_base, peso_gramos, estado,
                              talla, tipo_engaste, largo_cm, tipo_cierre,
                              tipo_maquinaria, resistencia_atm, codigo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR_JOYA = """
            UPDATE joya
            SET id_tipo = ?, rut_cliente = ?, material_base = ?, peso_gramos = ?, estado = ?,
                talla = ?, tipo_engaste = ?, largo_cm = ?, tipo_cierre = ?,
                tipo_maquinaria = ?, resistencia_atm = ?
            WHERE codigo = ?
            """;

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException
    {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
        List<Cliente> lista = new ArrayList<>();
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    lista.add(new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                            rs.getString("telefono")));
                }
            }
            return lista;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes desde la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException
    {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getRut());
                ps.setString(2, cliente.getNombreCompleto());
                ps.setString(3, cliente.getTelefono());
                verificarFilas(ps.executeUpdate(), "registrar el cliente");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public List<Joya> obtenerJoyas() throws PersistenciaException
    {
        String sql = """
                SELECT j.codigo, j.id_tipo, j.material_base, j.peso_gramos, j.estado,
                       j.talla, j.tipo_engaste, j.largo_cm, j.tipo_cierre,
                       j.tipo_maquinaria, j.resistencia_atm,
                       c.rut, c.nombre_completo, c.telefono
                FROM joya j
                INNER JOIN cliente c ON c.rut = j.rut_cliente
                ORDER BY j.codigo
                """;

        List<Joya> lista = new ArrayList<>();
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                            rs.getString("telefono"));
                    String codigo = rs.getString("codigo");
                    String material = rs.getString("material_base");
                    double peso = rs.getDouble("peso_gramos");
                    int idTipo = rs.getInt("id_tipo");

                    Joya joya;
                    if (idTipo == TIPO_ANILLO) {
                        joya = new Anillo(codigo, cliente, material, peso,
                                rs.getInt("talla"), rs.getString("tipo_engaste"));
                    } else if (idTipo == TIPO_COLLAR) {
                        joya = new Collar(codigo, cliente, material, peso,
                                rs.getInt("largo_cm"), rs.getString("tipo_cierre"));
                    } else {
                        joya = new Reloj(codigo, cliente, material, peso,
                                rs.getString("tipo_maquinaria"), rs.getInt("resistencia_atm"));
                    }
                    joya.setEstado(rs.getString("estado"));
                    lista.add(joya);
                }
            }
            return lista;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de joyas desde la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void insertar(Joya joya) throws PersistenciaException
    {
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR_JOYA)) {
                asignarParametros(ps, joya);
                verificarFilas(ps.executeUpdate(), "registrar la joya");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la joya en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void actualizar(Joya joya) throws PersistenciaException
    {
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_JOYA)) {
                asignarParametros(ps, joya);
                verificarFilas(ps.executeUpdate(), "actualizar la joya");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos de la joya.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException
    {
        Connection conn = null;

        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM joya WHERE codigo = ?")) {
                ps.setString(1, codigo);
                verificarFilas(ps.executeUpdate(), "eliminar la joya");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la joya.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    private void verificarFilas(int filasAfectadas, String operacion) throws SQLException
    {
        if (filasAfectadas != 1) {
            throw new SQLException("No se pudo " + operacion + ": filas afectadas = " + filasAfectadas + ".");
        }
    }

    private void asignarParametros(PreparedStatement ps, Joya joya) throws SQLException
    {
        int idTipo = TIPO_RELOJ;
        if (joya instanceof Anillo) {
            idTipo = TIPO_ANILLO;
        } else if (joya instanceof Collar) {
            idTipo = TIPO_COLLAR;
        }

        ps.setInt(1, idTipo);
        ps.setString(2, joya.getCliente().getRut());
        ps.setString(3, joya.getMaterialBase());
        ps.setDouble(4, joya.getPesoGramos());
        ps.setString(5, joya.getEstado());
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.INTEGER);

        if (joya instanceof Anillo anillo) {
            ps.setInt(6, anillo.getTalla());
            ps.setString(7, anillo.getTipoEngaste());
        } else if (joya instanceof Collar collar) {
            ps.setInt(8, collar.getLargoCm());
            ps.setString(9, collar.getTipoCierre());
        } else if (joya instanceof Reloj reloj) {
            ps.setString(10, reloj.getTipoMaquinaria());
            ps.setInt(11, reloj.getResistenciaAtm());
        }

        ps.setString(12, joya.getCodigo());
    }
}

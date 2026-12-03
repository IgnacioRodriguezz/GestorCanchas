package dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.Cliente;

public interface ClienteDAO {
	void guardar(Cliente cliente) throws SQLException;

	List<Cliente> listarTodos() throws SQLException;

	Optional<Cliente> buscarPorId(int id) throws SQLException;

	boolean actualizar(Cliente cliente) throws SQLException;

	boolean eliminar(int id) throws SQLException;
}

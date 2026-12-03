package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import dao.ClienteDAO;
import model.Cliente;

public class ClienteService {
	private final ClienteDAO clienteDAO;

	public ClienteService(ClienteDAO clienteDAO) {
		this.clienteDAO = clienteDAO;
	}

	public void registrarCliente(String nombre, String telefono, String email) throws SQLException {

		validarDatos(nombre, telefono);

		String emailLimpio = null;

		if (email != null && !email.isBlank()) {
			emailLimpio = email.trim();
		}

		clienteDAO.guardar(new Cliente(nombre.trim(), telefono.trim(), emailLimpio));
	}

	public List<Cliente> obtenerClientes() throws SQLException {
		return clienteDAO.listarTodos();
	}

	public Optional<Cliente> obtenerClientePorId(int id) throws SQLException {

		validarId(id);

		return clienteDAO.buscarPorId(id);
	}

	public boolean editarCliente(int id, String nombre, String telefono, String email) throws SQLException {

		validarId(id);
		validarDatos(nombre, telefono);

		String emailLimpio = null;

		if (email != null && !email.isBlank()) {
			emailLimpio = email.trim();
		}

		return clienteDAO.actualizar(new Cliente(id, nombre.trim(), telefono.trim(), emailLimpio));
	}

	public boolean eliminarCliente(int id) throws SQLException {

		validarId(id);

		return clienteDAO.eliminar(id);
	}

	private void validarDatos(String nombre, String telefono) {

		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre es obligatorio.");
		}

		if (telefono == null || telefono.isBlank()) {
			throw new IllegalArgumentException("El telefono es obligatorio.");
		}
	}

	private void validarId(int id) {

		if (id <= 0) {
			throw new IllegalArgumentException("El ID debe ser mayor que cero.");
		}
	}
}

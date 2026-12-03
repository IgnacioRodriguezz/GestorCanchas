package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import database.Conexion;
import model.Cliente;

public class ClienteDAOImpl implements ClienteDAO {

	@Override
	public void guardar(Cliente cliente) throws SQLException {

		String sql = """
				INSERT INTO clientes (nombre, telefono, email)
				VALUES (?, ?, ?)
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, cliente.getNombre());
			statement.setString(2, cliente.getTelefono());
			statement.setString(3, cliente.getEmail());

			statement.executeUpdate();
		}
	}

	@Override
	public List<Cliente> listarTodos() throws SQLException {

		String sql = """
				SELECT id, nombre, telefono, email
				FROM clientes
				ORDER BY nombre
				""";

		List<Cliente> clientes = new ArrayList<>();

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql);
				ResultSet resultado = statement.executeQuery()) {

			while (resultado.next()) {
				clientes.add(construirCliente(resultado));
			}
		}

		return clientes;
	}

	@Override
	public Optional<Cliente> buscarPorId(int id) throws SQLException {

		String sql = """
				SELECT id, nombre, telefono, email
				FROM clientes
				WHERE id = ?
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, id);

			try (ResultSet resultado = statement.executeQuery()) {

				if (resultado.next()) {
					return Optional.of(construirCliente(resultado));
				}
			}
		}

		return Optional.empty();
	}

	@Override
	public boolean actualizar(Cliente cliente) throws SQLException {

		String sql = """
				UPDATE clientes
				SET nombre = ?, telefono = ?, email = ?
				WHERE id = ?
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, cliente.getNombre());
			statement.setString(2, cliente.getTelefono());
			statement.setString(3, cliente.getEmail());
			statement.setInt(4, cliente.getId());

			if (statement.executeUpdate() > 0) {
				return true;
			}
		}

		return buscarPorId(cliente.getId()).isPresent();
	}

	@Override
	public boolean eliminar(int id) throws SQLException {

		String sql = "DELETE FROM clientes WHERE id = ?";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, id);

			return statement.executeUpdate() > 0;
		}
	}

	private Cliente construirCliente(ResultSet resultado) throws SQLException {

		return new Cliente(resultado.getInt("id"), resultado.getString("nombre"), resultado.getString("telefono"),
				resultado.getString("email"));
	}
}

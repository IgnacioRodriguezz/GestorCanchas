package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import database.Conexion;
import model.Cancha;
import model.Cliente;
import model.Horario;
import model.Reserva;

public class ReservaDAOImpl implements ReservaDAO {

	private static final String SELECT_COMPLETO = """
			SELECT r.id, r.fecha, r.hora_inicio, r.hora_fin, r.estado,
			       c.id AS cliente_id, c.nombre AS cliente_nombre,
			       c.telefono AS cliente_telefono, c.email AS cliente_email,
			       ca.id AS cancha_id, ca.nombre AS cancha_nombre,
			       ca.tipo AS cancha_tipo, ca.precio_hora AS cancha_precio_hora,
			       ca.techada AS cancha_techada
			FROM reservas r
			INNER JOIN clientes c ON c.id = r.cliente_id
			INNER JOIN canchas ca ON ca.id = r.cancha_id
			""";

	@Override
	public void guardar(Reserva reserva) throws SQLException {

		String sql = """
				INSERT INTO reservas (fecha, hora_inicio, hora_fin, estado, cliente_id, cancha_id)
				VALUES (?, ?, ?, ?, ?, ?)
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, reserva.getFecha());
			statement.setInt(2, reserva.getHorario().getHoraInicio());
			statement.setInt(3, reserva.getHorario().getHoraFin());
			statement.setString(4, reserva.getEstado());
			statement.setInt(5, reserva.getCliente().getId());
			statement.setInt(6, reserva.getCancha().getId());

			statement.executeUpdate();
		}
	}

	@Override
	public List<Reserva> listarTodas() throws SQLException {

		String sql = SELECT_COMPLETO + "ORDER BY r.fecha, r.hora_inicio";

		List<Reserva> reservas = new ArrayList<>();

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql);
				ResultSet resultado = statement.executeQuery()) {

			while (resultado.next()) {
				reservas.add(construirReserva(resultado));
			}
		}

		return reservas;
	}

	@Override
	public List<Reserva> listarPorFecha(String fecha) throws SQLException {

		String sql = SELECT_COMPLETO + """
				WHERE r.fecha = ?
				ORDER BY ca.nombre, r.hora_inicio
				""";

		List<Reserva> reservas = new ArrayList<>();

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, fecha);

			try (ResultSet resultado = statement.executeQuery()) {

				while (resultado.next()) {
					reservas.add(construirReserva(resultado));
				}
			}
		}

		return reservas;
	}

	@Override
	public Optional<Reserva> buscarPorId(int id) throws SQLException {

		String sql = SELECT_COMPLETO + "WHERE r.id = ?";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, id);

			try (ResultSet resultado = statement.executeQuery()) {

				if (resultado.next()) {
					return Optional.of(construirReserva(resultado));
				}
			}
		}

		return Optional.empty();
	}

	@Override
	public boolean existeSuperposicion(int canchaId, String fecha, Horario horario) throws SQLException {

		String sql = """
				SELECT 1
				FROM reservas
				WHERE cancha_id = ?
				  AND fecha = ?
				  AND estado <> ?
				  AND hora_inicio < ?
				  AND hora_fin > ?
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, canchaId);
			statement.setString(2, fecha);
			statement.setString(3, Reserva.ESTADO_CANCELADA);
			statement.setInt(4, horario.getHoraFin());
			statement.setInt(5, horario.getHoraInicio());

			try (ResultSet resultado = statement.executeQuery()) {
				return resultado.next();
			}
		}
	}

	@Override
	public boolean cancelar(int id) throws SQLException {

		String sql = """
				UPDATE reservas
				SET estado = ?
				WHERE id = ? AND estado <> ?
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, Reserva.ESTADO_CANCELADA);
			statement.setInt(2, id);
			statement.setString(3, Reserva.ESTADO_CANCELADA);

			return statement.executeUpdate() > 0;
		}
	}

	@Override
	public boolean eliminar(int id) throws SQLException {

		String sql = "DELETE FROM reservas WHERE id = ?";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, id);

			return statement.executeUpdate() > 0;
		}
	}

	private Reserva construirReserva(ResultSet resultado) throws SQLException {

		Cliente cliente = new Cliente(resultado.getInt("cliente_id"), resultado.getString("cliente_nombre"),
				resultado.getString("cliente_telefono"), resultado.getString("cliente_email"));

		Cancha cancha = Cancha.crear(resultado.getInt("cancha_id"), resultado.getString("cancha_nombre"),
				resultado.getString("cancha_tipo"), resultado.getDouble("cancha_precio_hora"),
				resultado.getBoolean("cancha_techada"));

		Horario horario = new Horario(resultado.getInt("hora_inicio"), resultado.getInt("hora_fin"));

		return new Reserva(resultado.getInt("id"), resultado.getString("fecha"), horario, cliente, cancha,
				resultado.getString("estado"));
	}
}

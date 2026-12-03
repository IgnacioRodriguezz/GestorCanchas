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

public class CanchaDAOImpl implements CanchaDAO {

	@Override
	public void guardar(Cancha cancha) throws SQLException {

		String sql = """
				INSERT INTO canchas (nombre, tipo, precio_hora, techada)
				VALUES (?, ?, ?, ?)
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setString(1, cancha.getNombre());
			statement.setString(2, cancha.getTipo());
			statement.setDouble(3, cancha.getPrecioHora());
			statement.setBoolean(4, cancha.isTechada());

			statement.executeUpdate();
		}
	}

	@Override
	public List<Cancha> listarTodas() throws SQLException {

		String sql = """
				SELECT id, nombre, tipo, precio_hora, techada
				FROM canchas
				ORDER BY tipo, nombre
				""";

		List<Cancha> canchas = new ArrayList<>();

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql);
				ResultSet resultado = statement.executeQuery()) {

			while (resultado.next()) {
				canchas.add(construirCancha(resultado));
			}
		}

		return canchas;
	}

	@Override
	public Optional<Cancha> buscarPorId(int id) throws SQLException {

		String sql = """
				SELECT id, nombre, tipo, precio_hora, techada
				FROM canchas
				WHERE id = ?
				""";

		try (Connection conexion = Conexion.obtenerConexion();
				PreparedStatement statement = conexion.prepareStatement(sql)) {

			statement.setInt(1, id);

			try (ResultSet resultado = statement.executeQuery()) {

				if (resultado.next()) {
					return Optional.of(construirCancha(resultado));
				}
			}
		}

		return Optional.empty();
	}

	private Cancha construirCancha(ResultSet resultado) throws SQLException {

		return Cancha.crear(resultado.getInt("id"), resultado.getString("nombre"), resultado.getString("tipo"),
				resultado.getDouble("precio_hora"), resultado.getBoolean("techada"));
	}
}

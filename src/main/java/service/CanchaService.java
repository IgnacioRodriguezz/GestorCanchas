package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import dao.CanchaDAO;
import model.Cancha;

public class CanchaService {
	private final CanchaDAO canchaDAO;

	public CanchaService(CanchaDAO canchaDAO) {
		this.canchaDAO = canchaDAO;
	}

	public List<Cancha> obtenerCanchas() throws SQLException {
		return canchaDAO.listarTodas();
	}

	public Optional<Cancha> obtenerCanchaPorId(int id) throws SQLException {

		if (id <= 0) {
			throw new IllegalArgumentException("El ID debe ser mayor que cero.");
		}

		return canchaDAO.buscarPorId(id);
	}
}

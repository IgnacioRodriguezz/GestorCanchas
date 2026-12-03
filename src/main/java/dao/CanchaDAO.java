package dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.Cancha;

public interface CanchaDAO {
	void guardar(Cancha cancha) throws SQLException;

	List<Cancha> listarTodas() throws SQLException;

	Optional<Cancha> buscarPorId(int id) throws SQLException;
}

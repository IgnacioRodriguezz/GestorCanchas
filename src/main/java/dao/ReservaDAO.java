package dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import model.Horario;
import model.Reserva;

public interface ReservaDAO {
	void guardar(Reserva reserva) throws SQLException;

	List<Reserva> listarTodas() throws SQLException;

	List<Reserva> listarPorFecha(String fecha) throws SQLException;

	Optional<Reserva> buscarPorId(int id) throws SQLException;

	boolean existeSuperposicion(int canchaId, String fecha, Horario horario) throws SQLException;

	boolean cancelar(int id) throws SQLException;

	boolean eliminar(int id) throws SQLException;
}

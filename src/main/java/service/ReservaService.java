package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import dao.CanchaDAO;
import dao.ClienteDAO;
import dao.ReservaDAO;
import exception.DuracionInvalidaException;
import exception.FueraDeHorarioComercialException;
import exception.HorarioOcupadoException;
import exception.ReservaException;
import model.Cancha;
import model.Cliente;
import model.Horario;
import model.Reserva;

public class ReservaService {
	public static final int HORA_APERTURA = 9;
	public static final int HORA_CIERRE = 23;

	private static final int DURACION_MINIMA = 1;
	private static final int DURACION_MAXIMA = 3;

	private static final Set<String> ESTADOS_VALIDOS = Set.of(Reserva.ESTADO_CONFIRMADA, Reserva.ESTADO_CANCELADA);

	private final ReservaDAO reservaDAO;
	private final ClienteDAO clienteDAO;
	private final CanchaDAO canchaDAO;

	public ReservaService(ReservaDAO reservaDAO, ClienteDAO clienteDAO, CanchaDAO canchaDAO) {
		this.reservaDAO = reservaDAO;
		this.clienteDAO = clienteDAO;
		this.canchaDAO = canchaDAO;
	}

	public double registrarReserva(int clienteId, int canchaId, String fecha, int horaInicio, int horaFin)
			throws SQLException, ReservaException {

		validarFecha(fecha);

		Horario horario = new Horario(horaInicio, horaFin);

		validarHorario(horario);

		Cliente cliente = clienteDAO.buscarPorId(clienteId)
				.orElseThrow(() -> new IllegalArgumentException("No existe un cliente con ID " + clienteId + "."));

		Cancha cancha = canchaDAO.buscarPorId(canchaId)
				.orElseThrow(() -> new IllegalArgumentException("No existe una cancha con ID " + canchaId + "."));

		if (reservaDAO.existeSuperposicion(canchaId, fecha, horario)) {
			throw new HorarioOcupadoException(
					"La cancha " + cancha.getNombre() + " ya esta reservada en ese horario del " + fecha + ".");
		}

		Reserva reserva = new Reserva(fecha, horario, cliente, cancha);

		reservaDAO.guardar(reserva);

		return reserva.getPrecioTotal();
	}

	public List<Reserva> obtenerReservas() throws SQLException {
		return reservaDAO.listarTodas();
	}

	public List<Reserva> obtenerReservasPorFecha(String fecha) throws SQLException, ReservaException {

		validarFecha(fecha);

		return reservaDAO.listarPorFecha(fecha);
	}

	public List<Reserva> obtenerReservasPorEstado(String estado) throws SQLException, ReservaException {

		if (estado == null || !ESTADOS_VALIDOS.contains(estado.toUpperCase())) {
			throw new ReservaException("Los estados posibles son " + ESTADOS_VALIDOS + ".");
		}

		List<Reserva> filtradas = new ArrayList<>();

		for (Reserva reserva : reservaDAO.listarTodas()) {

			if (reserva.getEstado().equalsIgnoreCase(estado)) {
				filtradas.add(reserva);
			}
		}

		return filtradas;
	}

	public Optional<Reserva> obtenerReservaPorId(int id) throws SQLException {

		validarId(id);

		return reservaDAO.buscarPorId(id);
	}

	public boolean cancelarReserva(int id) throws SQLException {

		validarId(id);

		return reservaDAO.cancelar(id);
	}

	public boolean eliminarReserva(int id) throws SQLException {

		validarId(id);

		return reservaDAO.eliminar(id);
	}

	public boolean[][] construirGrilla(String fecha, List<Cancha> canchas) throws SQLException, ReservaException {

		List<Reserva> reservas = obtenerReservasPorFecha(fecha);

		boolean[][] grilla = new boolean[canchas.size()][HORA_CIERRE - HORA_APERTURA];

		for (int fila = 0; fila < canchas.size(); fila++) {

			Cancha cancha = canchas.get(fila);

			for (Reserva reserva : reservas) {

				if (reserva.estaCancelada() || reserva.getCancha().getId() != cancha.getId()) {
					continue;
				}

				for (int columna = 0; columna < grilla[fila].length; columna++) {

					if (reserva.getHorario().contiene(HORA_APERTURA + columna)) {
						grilla[fila][columna] = true;
					}
				}
			}
		}

		return grilla;
	}

	public Map<String, Double> calcularRecaudacionPorCancha(String fecha) throws SQLException, ReservaException {

		Map<String, Double> recaudacion = new HashMap<>();

		for (Reserva reserva : obtenerReservasPorFecha(fecha)) {

			if (reserva.estaCancelada()) {
				continue;
			}

			String nombre = reserva.getCancha().getNombre();

			recaudacion.put(nombre, recaudacion.getOrDefault(nombre, 0.0) + reserva.getPrecioTotal());
		}

		return recaudacion;
	}

	private void validarHorario(Horario horario) throws ReservaException {

		if (horario.getHoraInicio() < HORA_APERTURA || horario.getHoraFin() > HORA_CIERRE) {
			throw new FueraDeHorarioComercialException(
					"El complejo abre de " + HORA_APERTURA + ":00 a " + HORA_CIERRE + ":00.");
		}

		int duracion = horario.getDuracionHoras();

		if (duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
			throw new DuracionInvalidaException(
					"La reserva debe durar entre " + DURACION_MINIMA + " y " + DURACION_MAXIMA + " horas.");
		}
	}

	private void validarFecha(String fecha) throws ReservaException {

		if (fecha == null || !fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
			throw new ReservaException("La fecha debe tener el formato AAAA-MM-DD.");
		}
	}

	private void validarId(int id) {

		if (id <= 0) {
			throw new IllegalArgumentException("El ID debe ser mayor que cero.");
		}
	}

}

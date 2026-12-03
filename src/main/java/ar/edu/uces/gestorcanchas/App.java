package ar.edu.uces.gestorcanchas;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import dao.CanchaDAO;
import dao.CanchaDAOImpl;
import dao.ClienteDAO;
import dao.ClienteDAOImpl;
import dao.ReservaDAO;
import dao.ReservaDAOImpl;
import database.Conexion;
import exception.ReservaException;
import model.Cancha;
import model.Cliente;
import model.Reserva;
import service.CanchaService;
import service.ClienteService;
import service.ReservaService;

public class App {

	public static void main(String[] args) {

		System.out.println("Probando conexion a MySQL...");

		try (Connection conexion = Conexion.obtenerConexion()) {

			System.out.println("PRUEBA EXITOSA: Java se conecto a la base " + conexion.getCatalog() + ".");

		} catch (SQLException e) {

			System.err.println("PRUEBA FALLIDA: no fue posible conectar. " + e.getMessage());
			return;
		}

		ClienteDAO clienteDAO = new ClienteDAOImpl();
		CanchaDAO canchaDAO = new CanchaDAOImpl();
		ReservaDAO reservaDAO = new ReservaDAOImpl();

		ClienteService clienteService = new ClienteService(clienteDAO);
		CanchaService canchaService = new CanchaService(canchaDAO);
		ReservaService reservaService = new ReservaService(reservaDAO, clienteDAO, canchaDAO);

		try (Scanner scanner = new Scanner(System.in)) {

			int opcion;

			do {
				mostrarMenu();

				opcion = leerEntero(scanner, "Seleccione una opcion: ");

				try {
					switch (opcion) {

					case 1 -> registrarCliente(scanner, clienteService);

					case 2 -> listarClientes(clienteService);

					case 3 -> buscarCliente(scanner, clienteService);

					case 4 -> editarCliente(scanner, clienteService);

					case 5 -> eliminarCliente(scanner, clienteService);

					case 6 -> listarCanchas(canchaService);

					case 7 -> registrarReserva(scanner, reservaService);

					case 8 -> listarReservasPorFecha(scanner, reservaService);

					case 9 -> listarReservasPorEstado(scanner, reservaService);

					case 10 -> mostrarGrilla(scanner, canchaService, reservaService);

					case 11 -> mostrarRecaudacion(scanner, reservaService);

					case 12 -> cancelarReserva(scanner, reservaService);

					case 13 -> eliminarReserva(scanner, reservaService);

					case 0 -> System.out.println("Hasta la proxima.");

					default -> System.out.println("Opcion invalida.");
					}

				} catch (ReservaException e) {

					System.out.println("No se pudo reservar: " + e.getMessage());

				} catch (IllegalArgumentException e) {

					System.out.println("Dato invalido: " + e.getMessage());

				} catch (SQLException e) {

					System.err.println("Error de base de datos: " + e.getMessage());
				}

			} while (opcion != 0);
		}
	}

	private static void mostrarMenu() {

		System.out.println();
		System.out.println("===== GESTOR DE CANCHAS =====");
		System.out.println("1.  Registrar cliente");
		System.out.println("2.  Listar clientes");
		System.out.println("3.  Buscar cliente por ID");
		System.out.println("4.  Editar cliente");
		System.out.println("5.  Eliminar cliente");
		System.out.println("6.  Listar canchas");
		System.out.println("7.  Registrar reserva");
		System.out.println("8.  Ver reservas de una fecha");
		System.out.println("9.  Ver reservas por estado");
		System.out.println("10. Ver grilla de disponibilidad");
		System.out.println("11. Ver recaudacion de una fecha");
		System.out.println("12. Cancelar reserva");
		System.out.println("13. Eliminar reserva");
		System.out.println("0.  Salir");
	}

	private static void registrarCliente(Scanner scanner, ClienteService service) throws SQLException {

		System.out.println();
		System.out.println("--- Registrar cliente ---");

		System.out.print("Nombre: ");
		String nombre = scanner.nextLine();

		System.out.print("Telefono: ");
		String telefono = scanner.nextLine();

		System.out.print("Email (opcional): ");
		String email = scanner.nextLine();

		service.registrarCliente(nombre, telefono, email);

		System.out.println("Cliente registrado correctamente.");
	}

	private static void listarClientes(ClienteService service) throws SQLException {

		System.out.println();
		System.out.println("--- Clientes ---");

		List<Cliente> clientes = service.obtenerClientes();

		if (clientes.isEmpty()) {
			System.out.println("No hay clientes registrados.");
			return;
		}

		clientes.forEach(System.out::println);
	}

	private static void buscarCliente(Scanner scanner, ClienteService service) throws SQLException {

		int id = leerEntero(scanner, "Ingrese el ID: ");

		Optional<Cliente> cliente = service.obtenerClientePorId(id);

		cliente.ifPresentOrElse(System.out::println, () -> System.out.println("No se encontro el cliente."));
	}

	private static void editarCliente(Scanner scanner, ClienteService service) throws SQLException {

		System.out.println();
		System.out.println("--- Editar cliente ---");

		int id = leerEntero(scanner, "ID del cliente: ");

		Optional<Cliente> cliente = service.obtenerClientePorId(id);

		if (cliente.isEmpty()) {
			System.out.println("No existe un cliente con ese ID.");
			return;
		}

		System.out.println("Cliente actual: " + cliente.get());

		System.out.print("Nuevo nombre: ");
		String nombre = scanner.nextLine();

		System.out.print("Nuevo telefono: ");
		String telefono = scanner.nextLine();

		System.out.print("Nuevo email (opcional): ");
		String email = scanner.nextLine();

		if (service.editarCliente(id, nombre, telefono, email)) {
			System.out.println("Cliente actualizado correctamente.");
		} else {
			System.out.println("No existe un cliente con ese ID.");
		}
	}

	private static void eliminarCliente(Scanner scanner, ClienteService service) throws SQLException {

		int id = leerEntero(scanner, "ID del cliente a eliminar: ");

		if (service.eliminarCliente(id)) {
			System.out.println("Cliente eliminado correctamente.");
		} else {
			System.out.println("No existe un cliente con ese ID.");
		}
	}

	private static void listarCanchas(CanchaService service) throws SQLException {

		System.out.println();
		System.out.println("--- Canchas ---");

		List<Cancha> canchas = service.obtenerCanchas();

		if (canchas.isEmpty()) {
			System.out.println("No hay canchas registradas.");
			return;
		}

		canchas.forEach(System.out::println);
	}

	private static void registrarReserva(Scanner scanner, ReservaService service)
			throws SQLException, ReservaException {

		System.out.println();
		System.out.println("--- Registrar reserva ---");

		int clienteId = leerEntero(scanner, "ID del cliente: ");
		int canchaId = leerEntero(scanner, "ID de la cancha: ");

		System.out.print("Fecha (AAAA-MM-DD): ");
		String fecha = scanner.nextLine().trim();

		int horaInicio = leerEntero(scanner, "Hora de inicio (" + ReservaService.HORA_APERTURA + " a "
				+ ReservaService.HORA_CIERRE + "): ");

		int horaFin = leerEntero(scanner, "Hora de fin: ");

		double total = service.registrarReserva(clienteId, canchaId, fecha, horaInicio, horaFin);

		System.out.println("Reserva registrada correctamente. Total a cobrar: $" + total);
	}

	private static void listarReservasPorFecha(Scanner scanner, ReservaService service)
			throws SQLException, ReservaException {

		System.out.print("Fecha (AAAA-MM-DD): ");
		String fecha = scanner.nextLine().trim();

		List<Reserva> reservas = service.obtenerReservasPorFecha(fecha);

		if (reservas.isEmpty()) {
			System.out.println("No hay reservas para esa fecha.");
			return;
		}

		reservas.forEach(System.out::println);
	}

	private static void listarReservasPorEstado(Scanner scanner, ReservaService service)
			throws SQLException, ReservaException {

		System.out.print("Estado (CONFIRMADA o CANCELADA): ");
		String estado = scanner.nextLine().trim();

		List<Reserva> reservas = service.obtenerReservasPorEstado(estado);

		if (reservas.isEmpty()) {
			System.out.println("No hay reservas con ese estado.");
			return;
		}

		reservas.forEach(System.out::println);
	}

	private static void mostrarGrilla(Scanner scanner, CanchaService canchaService, ReservaService reservaService)
			throws SQLException, ReservaException {

		System.out.print("Fecha (AAAA-MM-DD): ");
		String fecha = scanner.nextLine().trim();

		List<Cancha> canchas = canchaService.obtenerCanchas();

		if (canchas.isEmpty()) {
			System.out.println("No hay canchas registradas.");
			return;
		}

		boolean[][] grilla = reservaService.construirGrilla(fecha, canchas);

		String[] encabezados = new String[ReservaService.HORA_CIERRE - ReservaService.HORA_APERTURA];

		for (int i = 0; i < encabezados.length; i++) {
			encabezados[i] = String.format("%02d", ReservaService.HORA_APERTURA + i);
		}

		System.out.println();
		System.out.println("Disponibilidad del " + fecha + "   (. libre  X ocupado)");
		System.out.print(String.format("%-14s", ""));

		for (String encabezado : encabezados) {
			System.out.print(encabezado + " ");
		}

		System.out.println();

		for (int fila = 0; fila < canchas.size(); fila++) {

			System.out.print(String.format("%-14s", canchas.get(fila).getNombre()));

			for (int columna = 0; columna < grilla[fila].length; columna++) {

				if (grilla[fila][columna]) {
					System.out.print(" X ");
				} else {
					System.out.print(" . ");
				}
			}

			System.out.println();
		}
	}

	private static void mostrarRecaudacion(Scanner scanner, ReservaService service)
			throws SQLException, ReservaException {

		System.out.print("Fecha (AAAA-MM-DD): ");
		String fecha = scanner.nextLine().trim();

		Map<String, Double> recaudacion = service.calcularRecaudacionPorCancha(fecha);

		if (recaudacion.isEmpty()) {
			System.out.println("No hay reservas confirmadas para esa fecha.");
			return;
		}

		System.out.println();
		System.out.println("--- Recaudacion del " + fecha + " ---");

		double total = 0;

		for (Map.Entry<String, Double> entrada : recaudacion.entrySet()) {

			System.out.println(entrada.getKey() + ": $" + entrada.getValue());

			total = total + entrada.getValue();
		}

		System.out.println("TOTAL: $" + total);
	}

	private static void cancelarReserva(Scanner scanner, ReservaService service) throws SQLException {

		int id = leerEntero(scanner, "ID de la reserva a cancelar: ");

		if (service.cancelarReserva(id)) {
			System.out.println("Reserva cancelada correctamente.");
		} else {
			System.out.println("No existe una reserva activa con ese ID.");
		}
	}

	private static void eliminarReserva(Scanner scanner, ReservaService service) throws SQLException {

		int id = leerEntero(scanner, "ID de la reserva a eliminar: ");

		if (service.eliminarReserva(id)) {
			System.out.println("Reserva eliminada correctamente.");
		} else {
			System.out.println("No existe una reserva con ese ID.");
		}
	}

	private static int leerEntero(Scanner scanner, String mensaje) {

		System.out.print(mensaje);

		String entrada = scanner.nextLine().trim();

		try {
			return Integer.parseInt(entrada);

		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Ingrese un numero entero valido.");
		}
	}
}

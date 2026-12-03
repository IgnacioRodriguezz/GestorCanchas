package model;

public class Reserva {
	public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
	public static final String ESTADO_CANCELADA = "CANCELADA";

	private int id;
	private String fecha;
	private Horario horario;
	private Cliente cliente;
	private Cancha cancha;
	private String estado;

	public Reserva() {
	}

	public Reserva(String fecha, Horario horario, Cliente cliente, Cancha cancha) {
		this.fecha = fecha;
		this.horario = horario;
		this.cliente = cliente;
		this.cancha = cancha;
		this.estado = ESTADO_CONFIRMADA;
	}

	public Reserva(int id, String fecha, Horario horario, Cliente cliente, Cancha cancha, String estado) {
		this.id = id;
		this.fecha = fecha;
		this.horario = horario;
		this.cliente = cliente;
		this.cancha = cancha;
		this.estado = estado;
	}

	public double getPrecioTotal() {
		return cancha.calcularPrecio(horario);
	}

	public boolean estaCancelada() {
		return ESTADO_CANCELADA.equals(estado);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public Horario getHorario() {
		return horario;
	}

	public void setHorario(Horario horario) {
		this.horario = horario;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public void setCancha(Cancha cancha) {
		this.cancha = cancha;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	@Override
	public String toString() {
		return "[" + id + "] " + fecha + " " + horario + " | " + cancha.getNombre() + " (" + cancha.getTipo() + ")"
				+ " | " + cliente.getNombre() + " | " + estado + " | $" + getPrecioTotal();
	}
}

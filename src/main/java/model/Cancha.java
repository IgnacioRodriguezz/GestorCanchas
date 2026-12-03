package model;

public abstract class Cancha {
	public static final String TIPO_FUTBOL5 = "FUTBOL5";
	public static final String TIPO_PADEL = "PADEL";

	private int id;
	private String nombre;
	private double precioHora;
	private boolean techada;

	protected Cancha() {
	}

	protected Cancha(String nombre, double precioHora, boolean techada) {
		this.nombre = nombre;
		this.precioHora = precioHora;
		this.techada = techada;
	}

	protected Cancha(int id, String nombre, double precioHora, boolean techada) {
		this.id = id;
		this.nombre = nombre;
		this.precioHora = precioHora;
		this.techada = techada;
	}

	public static Cancha crear(int id, String nombre, String tipo, double precioHora, boolean techada) {
		if (TIPO_PADEL.equals(tipo)) {
			return new CanchaPadel(id, nombre, precioHora, techada);
		}

		return new CanchaFutbol5(id, nombre, precioHora, techada);
	}

	public abstract String getTipo();

	public abstract int getCapacidad();

	public abstract double calcularPrecio(Horario horario);

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public double getPrecioHora() {
		return precioHora;
	}

	public void setPrecioHora(double precioHora) {
		this.precioHora = precioHora;
	}

	public boolean isTechada() {
		return techada;
	}

	public void setTechada(boolean techada) {
		this.techada = techada;
	}

	@Override
	public String toString() {
		String detalle = getCapacidad() + " jugadores, $" + precioHora + " por hora";

		if (techada) {
			detalle = detalle + ", techada";
		}

		return "[" + id + "] " + nombre + " - " + getTipo() + " (" + detalle + ")";
	}
}

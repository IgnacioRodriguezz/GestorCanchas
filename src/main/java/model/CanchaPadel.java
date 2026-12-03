package model;

public class CanchaPadel extends Cancha {
	private static final double RECARGO_TECHADA = 0.20;
	private static final int CAPACIDAD = 4;

	public CanchaPadel() {
		super();
	}

	public CanchaPadel(String nombre, double precioHora, boolean techada) {
		super(nombre, precioHora, techada);
	}

	public CanchaPadel(int id, String nombre, double precioHora, boolean techada) {
		super(id, nombre, precioHora, techada);
	}

	@Override
	public String getTipo() {
		return TIPO_PADEL;
	}

	@Override
	public int getCapacidad() {
		return CAPACIDAD;
	}

	@Override
	public double calcularPrecio(Horario horario) {
		double total = getPrecioHora() * horario.getDuracionHoras();

		if (isTechada()) {
			total = total + total * RECARGO_TECHADA;
		}

		return total;
	}
}

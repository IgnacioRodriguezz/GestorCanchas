package model;

public class CanchaFutbol5 extends Cancha {
	private static final int HORA_DESDE_QUE_SE_USA_LUZ = 19;
	private static final double RECARGO_LUZ = 0.30;
	private static final int CAPACIDAD = 10;

	public CanchaFutbol5() {
		super();
	}

	public CanchaFutbol5(String nombre, double precioHora, boolean techada) {
		super(nombre, precioHora, techada);
	}

	public CanchaFutbol5(int id, String nombre, double precioHora, boolean techada) {
		super(id, nombre, precioHora, techada);
	}

	@Override
	public String getTipo() {
		return TIPO_FUTBOL5;
	}

	@Override
	public int getCapacidad() {
		return CAPACIDAD;
	}

	@Override
	public double calcularPrecio(Horario horario) {
		double total = 0;

		for (int hora = horario.getHoraInicio(); hora < horario.getHoraFin(); hora++) {

			double precio = getPrecioHora();

			if (hora >= HORA_DESDE_QUE_SE_USA_LUZ) {
				precio = precio + precio * RECARGO_LUZ;
			}

			total = total + precio;
		}

		return total;
	}
}

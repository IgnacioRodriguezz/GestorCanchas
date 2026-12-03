package exception;

public class FueraDeHorarioComercialException extends ReservaException {
	private static final long serialVersionUID = 1L;

	public FueraDeHorarioComercialException(String mensaje) {
		super(mensaje);
	}
}

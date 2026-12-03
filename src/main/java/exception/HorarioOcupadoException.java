package exception;

public class HorarioOcupadoException extends ReservaException {
	private static final long serialVersionUID = 1L;

	public HorarioOcupadoException(String mensaje) {
		super(mensaje);
	}
}

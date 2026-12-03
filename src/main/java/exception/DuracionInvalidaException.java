package exception;

public class DuracionInvalidaException extends ReservaException {
	private static final long serialVersionUID = 1L;

	public DuracionInvalidaException(String mensaje) {
		super(mensaje);
	}
}

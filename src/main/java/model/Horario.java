package model;

public class Horario {
	private int horaInicio;
	private int horaFin;

	public Horario() {
	}

	public Horario(int horaInicio, int horaFin) {
		this.horaInicio = horaInicio;
		this.horaFin = horaFin;
	}

	public int getDuracionHoras() {
		return horaFin - horaInicio;
	}

	public boolean contiene(int hora) {
		return hora >= horaInicio && hora < horaFin;
	}

	public int getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(int horaInicio) {
		this.horaInicio = horaInicio;
	}

	public int getHoraFin() {
		return horaFin;
	}

	public void setHoraFin(int horaFin) {
		this.horaFin = horaFin;
	}

	@Override
	public String toString() {
		return String.format("%02d:00 a %02d:00", horaInicio, horaFin);
	}
}

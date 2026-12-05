package hu.nje.beadando.model;

public class NyitasKeres {

	private String instrumentum = "EUR_USD";
	private Integer mennyiseg;

	public String getInstrumentum() {
		return instrumentum;
	}

	public void setInstrumentum(String instrumentum) {
		this.instrumentum = instrumentum;
	}

	public Integer getMennyiseg() {
		return mennyiseg;
	}

	public void setMennyiseg(Integer mennyiseg) {
		this.mennyiseg = mennyiseg;
	}

}

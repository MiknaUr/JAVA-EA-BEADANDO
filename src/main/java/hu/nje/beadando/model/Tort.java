package hu.nje.beadando.model;

public record Tort(int szamlalo, int nevezo) {

	@Override
	public String toString() {
		return nevezo == 1 ? String.valueOf(szamlalo) : szamlalo + "/" + nevezo;
	}

}

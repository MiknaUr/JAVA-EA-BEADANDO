package hu.nje.beadando.service;

import hu.nje.beadando.model.Tort;
import org.springframework.stereotype.Service;

@Service
public class TortSzamologep {

	public Tort egyszerusit(long szamlalo, long nevezo) {
		if (nevezo == 0) {
			throw new IllegalArgumentException("A nevező nem lehet nulla!");
		}
		if (nevezo < 0) {
			szamlalo = -szamlalo;
			nevezo = -nevezo;
		}
		long lnko = lnko(Math.abs(szamlalo), nevezo);
		return new Tort(Math.toIntExact(szamlalo / lnko), Math.toIntExact(nevezo / lnko));
	}

	public Tort osszead(Tort a, Tort b) {
		return egyszerusit((long) a.szamlalo() * b.nevezo() + (long) b.szamlalo() * a.nevezo(), (long) a.nevezo() * b.nevezo());
	}

	public Tort kivon(Tort a, Tort b) {
		return egyszerusit((long) a.szamlalo() * b.nevezo() - (long) b.szamlalo() * a.nevezo(), (long) a.nevezo() * b.nevezo());
	}

	public Tort szoroz(Tort a, Tort b) {
		return egyszerusit((long) a.szamlalo() * b.szamlalo(), (long) a.nevezo() * b.nevezo());
	}

	public Tort oszt(Tort a, Tort b) {
		if (b.szamlalo() == 0) {
			throw new IllegalArgumentException("Nullával nem lehet osztani!");
		}
		return egyszerusit((long) a.szamlalo() * b.nevezo(), (long) a.nevezo() * b.szamlalo());
	}

	public double tizedes(Tort tort) {
		return (double) tort.szamlalo() / tort.nevezo();
	}

	private long lnko(long a, long b) {
		while (b != 0) {
			long maradek = a % b;
			a = b;
			b = maradek;
		}
		return a;
	}

}

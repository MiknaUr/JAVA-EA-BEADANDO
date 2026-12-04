package hu.nje.beadando.service;

import hu.nje.beadando.model.Tort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TortSzamologepTest {

	private TortSzamologep szamologep;

	@BeforeEach
	void setUp() {
		szamologep = new TortSzamologep();
	}

	@Test
	@DisplayName("Összeadás különböző nevezőkkel")
	void testOsszead() {
		assertEquals(new Tort(5, 6), szamologep.osszead(new Tort(1, 2), new Tort(1, 3)));
	}

	@Test
	@DisplayName("Összeadás egyszerűsítéssel")
	void testOsszead_Egyszerusitessel() {
		assertEquals(new Tort(1, 2), szamologep.osszead(new Tort(1, 4), new Tort(1, 4)));
	}

	@Test
	@DisplayName("Kivonás pozitív eredménnyel")
	void testKivon() {
		assertEquals(new Tort(1, 2), szamologep.kivon(new Tort(3, 4), new Tort(1, 4)));
	}

	@Test
	@DisplayName("Kivonás negatív eredménnyel")
	void testKivon_NegativEredmeny() {
		assertEquals(new Tort(-1, 6), szamologep.kivon(new Tort(1, 3), new Tort(1, 2)));
	}

	@Test
	@DisplayName("Szorzás pozitív törtekkel")
	void testSzoroz() {
		assertEquals(new Tort(1, 2), szamologep.szoroz(new Tort(2, 3), new Tort(3, 4)));
	}

	@Test
	@DisplayName("Szorzás negatív törttel")
	void testSzoroz_NegativTorttel() {
		assertEquals(new Tort(-2, 3), szamologep.szoroz(new Tort(-2, 5), new Tort(5, 3)));
	}

	@Test
	@DisplayName("Osztás egész eredménnyel")
	void testOszt() {
		Tort eredmeny = szamologep.oszt(new Tort(1, 2), new Tort(1, 4));
		assertEquals(new Tort(2, 1), eredmeny);
		assertEquals("2", eredmeny.toString());
	}

	@Test
	@DisplayName("A nullával való osztás kivételt dob")
	void testOszt_Nullaval() {
		IllegalArgumentException kivetel = assertThrows(IllegalArgumentException.class, () -> szamologep.oszt(new Tort(1, 2), new Tort(0, 5)));
		assertEquals("Nullával nem lehet osztani!", kivetel.getMessage());
	}

	@Test
	@DisplayName("A nulla nevező kivételt dob")
	void testEgyszerusit_NullaNevezo() {
		assertThrows(IllegalArgumentException.class, () -> szamologep.egyszerusit(1, 0));
	}

	@Test
	@DisplayName("A negatív nevező előjele a számlálóba kerül")
	void testEgyszerusit_NegativNevezo() {
		assertEquals(new Tort(-1, 2), szamologep.egyszerusit(3, -6));
		assertEquals(new Tort(1, 2), szamologep.egyszerusit(-3, -6));
	}

	@Test
	@DisplayName("A nulla számlálójú tört alakja 0")
	void testEgyszerusit_NullaSzamlalo() {
		Tort eredmeny = szamologep.egyszerusit(0, 7);
		assertEquals(new Tort(0, 1), eredmeny);
		assertEquals("0", eredmeny.toString());
	}

	@Test
	@DisplayName("Túlcsordulás szorzásnál (felső határ)")
	void testSzoroz_Tulcsordulas() {
		assertThrows(ArithmeticException.class, () -> szamologep.szoroz(new Tort(Integer.MAX_VALUE, 1), new Tort(2, 1)));
	}

	@Test
	@DisplayName("Végtelen tizedes tört alak")
	void testTizedes_VegtelenTizedes() {
		assertEquals(0.3333333333333333, szamologep.tizedes(new Tort(1, 3)), 0.0000000000000001);
	}

}

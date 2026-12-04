package hu.nje.beadando.util;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatum {

	private static final Locale MAGYAR = Locale.of("hu", "HU");
	private static final DateTimeFormatter IDOPONT = DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm:ss").withZone(ZoneId.of("Europe/Budapest"));

	private Formatum() {
	}

	public static String osszeg(double ertek) {
		NumberFormat format = NumberFormat.getNumberInstance(MAGYAR);
		format.setMinimumFractionDigits(2);
		format.setMaximumFractionDigits(2);
		return format.format(ertek);
	}

	public static String idopont(String rfc3339) {
		return IDOPONT.format(Instant.parse(rfc3339));
	}

	public static String ar(String ertek) {
		return ertek.replace('.', ',');
	}

}

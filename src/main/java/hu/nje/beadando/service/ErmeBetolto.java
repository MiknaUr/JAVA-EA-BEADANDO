package hu.nje.beadando.service;

import hu.nje.beadando.model.Erme;
import hu.nje.beadando.repository.ErmeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class ErmeBetolto implements CommandLineRunner {

	private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("yyyy.MM.dd");

	private final ErmeRepository repo;

	public ErmeBetolto(ErmeRepository repo) {
		this.repo = repo;
	}

	@Override
	public void run(String... args) throws Exception {
		if (repo.count() > 0) {
			return;
		}
		ClassPathResource fajl = new ClassPathResource("adatok/erme.txt");
		try (BufferedReader olvaso = new BufferedReader(new InputStreamReader(fajl.getInputStream(), StandardCharsets.UTF_8))) {
			olvaso.readLine();
			String sor;
			while ((sor = olvaso.readLine()) != null) {
				if (sor.isBlank()) {
					continue;
				}
				String[] m = sor.split("\t", -1);
				repo.save(new Erme(
						Integer.parseInt(m[1].trim()),
						Double.parseDouble(m[2].trim().replace(',', '.')),
						Long.parseLong(m[3].trim()),
						LocalDate.parse(m[4].trim(), DATUM),
						m.length > 5 && !m[5].isBlank() ? LocalDate.parse(m[5].trim(), DATUM) : null));
			}
		}
	}

}

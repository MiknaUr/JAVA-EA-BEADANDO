package hu.nje.beadando.controller;

import hu.nje.beadando.model.Erme;
import hu.nje.beadando.repository.ErmeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ermek")
public class ErmeRestController {

	private final ErmeRepository repo;

	public ErmeRestController(ErmeRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public Iterable<Erme> olvasMind() {
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> olvasEgy(@PathVariable Long id) {
		return repo.findById(id)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> nincsIlyen(id));
	}

	@PostMapping
	public ResponseEntity<?> letrehoz(@RequestBody Erme uj) {
		String hiba = ellenoriz(uj);
		if (hiba != null) {
			return ResponseEntity.badRequest().body(Map.of("hiba", hiba));
		}
		uj.setId(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(uj));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> modosit(@PathVariable Long id, @RequestBody Erme adat) {
		String hiba = ellenoriz(adat);
		if (hiba != null) {
			return ResponseEntity.badRequest().body(Map.of("hiba", hiba));
		}
		return repo.findById(id)
				.<ResponseEntity<?>>map(e -> {
					e.setCimlet(adat.getCimlet());
					e.setTomeg(adat.getTomeg());
					e.setDarab(adat.getDarab());
					e.setKiadas(adat.getKiadas());
					e.setBevonas(adat.getBevonas());
					return ResponseEntity.ok(repo.save(e));
				})
				.orElseGet(() -> nincsIlyen(id));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> torol(@PathVariable Long id) {
		if (!repo.existsById(id)) {
			return nincsIlyen(id);
		}
		repo.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	private ResponseEntity<?> nincsIlyen(Long id) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("hiba", "Nem található érme ezzel az azonosítóval: " + id));
	}

	private String ellenoriz(Erme e) {
		if (e.getCimlet() == null || e.getCimlet() <= 0) {
			return "A címlet megadása kötelező, és pozitív egész számnak kell lennie.";
		}
		if (e.getTomeg() == null || e.getTomeg() <= 0) {
			return "A tömeg megadása kötelező, és pozitív számnak kell lennie.";
		}
		if (e.getDarab() == null || e.getDarab() < 0) {
			return "A darabszám megadása kötelező, és nem lehet negatív.";
		}
		if (e.getKiadas() == null) {
			return "A kiadás dátumának megadása kötelező.";
		}
		if (e.getBevonas() != null && e.getBevonas().isBefore(e.getKiadas())) {
			return "A bevonás dátuma nem lehet korábbi a kiadás dátumánál.";
		}
		return null;
	}

}

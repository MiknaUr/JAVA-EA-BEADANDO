package hu.nje.beadando.controller;

import hu.nje.beadando.model.ArfolyamKeres;
import hu.nje.beadando.service.MnbService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class SoapController {

	private final MnbService mnbService;

	public SoapController(MnbService mnbService) {
		this.mnbService = mnbService;
	}

	@GetMapping("/soap")
	public String urlap(Model model) {
		ArfolyamKeres keres = new ArfolyamKeres();
		keres.setDeviza("EUR");
		keres.setKezdoDatum(LocalDate.now().minusMonths(1).toString());
		keres.setVegDatum(LocalDate.now().toString());
		model.addAttribute("keres", keres);
		devizak(model);
		return "soap";
	}

	@PostMapping("/soap")
	public String eredmeny(@ModelAttribute("keres") ArfolyamKeres keres, Model model) {
		devizak(model);
		try {
			model.addAttribute("arfolyamok", mnbService.getExchangeRates(keres.getDeviza(), keres.getKezdoDatum(), keres.getVegDatum()));
		} catch (Exception e) {
			model.addAttribute("hiba", "Az árfolyamok lekérdezése nem sikerült, kérjük, próbálja újra később.");
		}
		return "soap";
	}

	private void devizak(Model model) {
		try {
			model.addAttribute("devizak", mnbService.getCurrencies());
		} catch (Exception e) {
			model.addAttribute("devizak", List.of());
			model.addAttribute("hiba", "Az MNB szolgáltatás jelenleg nem érhető el, kérjük, próbálja újra később.");
		}
	}

}

package hu.nje.beadando.controller;

import hu.nje.beadando.model.Tort;
import hu.nje.beadando.model.TortUrlap;
import hu.nje.beadando.service.TortSzamologep;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Locale;

@Controller
public class TesztController {

	private final TortSzamologep szamologep;

	public TesztController(TortSzamologep szamologep) {
		this.szamologep = szamologep;
	}

	@GetMapping("/teszt")
	public String urlap(Model model) {
		model.addAttribute("urlap", new TortUrlap());
		return "teszt";
	}

	@PostMapping("/teszt")
	public String szamol(@ModelAttribute("urlap") TortUrlap urlap, BindingResult kotes, Model model) {
		if (kotes.hasErrors()) {
			model.addAttribute("hiba", "Kérjük, minden mezőbe egész számot adjon meg!");
			return "teszt";
		}
		try {
			Tort a = szamologep.egyszerusit(urlap.getSzamlalo1(), urlap.getNevezo1());
			Tort b = szamologep.egyszerusit(urlap.getSzamlalo2(), urlap.getNevezo2());
			String muvelet = urlap.getMuvelet();
			Tort eredmeny;
			if ("osszeadas".equals(muvelet)) {
				eredmeny = szamologep.osszead(a, b);
				model.addAttribute("jel", "+");
			} else if ("kivonas".equals(muvelet)) {
				eredmeny = szamologep.kivon(a, b);
				model.addAttribute("jel", "-");
			} else if ("szorzas".equals(muvelet)) {
				eredmeny = szamologep.szoroz(a, b);
				model.addAttribute("jel", "×");
			} else if ("osztas".equals(muvelet)) {
				eredmeny = szamologep.oszt(a, b);
				model.addAttribute("jel", ":");
			} else {
				throw new IllegalArgumentException("Ismeretlen művelet!");
			}
			model.addAttribute("eredmeny", eredmeny.toString());
			model.addAttribute("tizedes", String.format(Locale.of("hu", "HU"), "%.4f", szamologep.tizedes(eredmeny)));
		} catch (IllegalArgumentException e) {
			model.addAttribute("hiba", e.getMessage());
		} catch (ArithmeticException e) {
			model.addAttribute("hiba", "Az eredmény túl nagy, kérjük, adjon meg kisebb számokat!");
		}
		return "teszt";
	}

}

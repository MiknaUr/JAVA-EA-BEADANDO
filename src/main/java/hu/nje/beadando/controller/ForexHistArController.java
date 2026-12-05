package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.instrument.Candlestick;
import com.oanda.v20.instrument.CandlestickData;
import com.oanda.v20.instrument.CandlestickGranularity;
import com.oanda.v20.instrument.InstrumentCandlesRequest;
import com.oanda.v20.primitives.InstrumentName;
import hu.nje.beadando.model.HistAr;
import hu.nje.beadando.model.HistArKeres;
import hu.nje.beadando.model.Instrumentumok;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ForexHistArController {

	private static final Map<String, String> GRANULARITASOK = new LinkedHashMap<>();

	static {
		GRANULARITASOK.put("M1", "1 perc");
		GRANULARITASOK.put("M5", "5 perc");
		GRANULARITASOK.put("M15", "15 perc");
		GRANULARITASOK.put("M30", "30 perc");
		GRANULARITASOK.put("H1", "1 óra");
		GRANULARITASOK.put("H4", "4 óra");
		GRANULARITASOK.put("D", "1 nap");
		GRANULARITASOK.put("W", "1 hét");
		GRANULARITASOK.put("M", "1 hónap");
	}

	private final Context ctx;

	public ForexHistArController(Context ctx) {
		this.ctx = ctx;
	}

	@GetMapping("/forex/histar")
	public String urlap(Model model) {
		model.addAttribute("keres", new HistArKeres());
		listak(model);
		return "forex-histar";
	}

	@PostMapping("/forex/histar")
	public String arak(@ModelAttribute("keres") HistArKeres keres, Model model) {
		listak(model);
		if (!Instrumentumok.LISTA.contains(keres.getInstrumentum()) || !GRANULARITASOK.containsKey(keres.getGranularitas())) {
			model.addAttribute("hiba", "Kérjük, a listából válasszon instrumentumot és időközt.");
			return "forex-histar";
		}
		try {
			InstrumentCandlesRequest request = new InstrumentCandlesRequest(new InstrumentName(keres.getInstrumentum()));
			request.setGranularity(CandlestickGranularity.valueOf(keres.getGranularitas()));
			request.setCount(10L);
			List<HistAr> arak = new ArrayList<>();
			for (Candlestick gyertya : ctx.instrument.candles(request).getCandles()) {
				CandlestickData kozep = gyertya.getMid();
				arak.add(new HistAr(
						Formatum.idopont(gyertya.getTime().toString()),
						Formatum.ar(kozep.getO().toString()),
						Formatum.ar(kozep.getH().toString()),
						Formatum.ar(kozep.getL().toString()),
						Formatum.ar(kozep.getC().toString()),
						Boolean.TRUE.equals(gyertya.getComplete())));
			}
			model.addAttribute("arak", arak.reversed());
			model.addAttribute("fejlec", keres.getInstrumentum().replace('_', '/') + ", " + GRANULARITASOK.get(keres.getGranularitas()));
		} catch (Exception e) {
			model.addAttribute("hiba", "A historikus árak lekérdezése nem sikerült. Kérjük, próbálja újra később, vagy ellenőrizze a .env fájlban megadott tokent és számlaazonosítót.");
		}
		return "forex-histar";
	}

	private void listak(Model model) {
		model.addAttribute("instrumentumok", Instrumentumok.LISTA);
		model.addAttribute("granularitasok", GRANULARITASOK);
	}

}

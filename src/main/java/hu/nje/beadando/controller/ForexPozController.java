package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import com.oanda.v20.trade.Trade;
import hu.nje.beadando.model.Pozicio;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ForexPozController {

	private final Context ctx;
	private final AccountID accountId;

	public ForexPozController(Context ctx, AccountID accountId) {
		this.ctx = ctx;
		this.accountId = accountId;
	}

	@GetMapping("/forex/poz")
	public String pozicik(Model model) {
		try {
			List<Pozicio> pozicik = new ArrayList<>();
			for (Trade trade : ctx.trade.listOpen(accountId).getTrades()) {
				double mennyiseg = trade.getCurrentUnits().doubleValue();
				pozicik.add(new Pozicio(
						trade.getId().toString(),
						trade.getInstrument().toString().replace('_', '/'),
						Formatum.idopont(trade.getOpenTime().toString()),
						mennyiseg > 0 ? "Long" : "Short",
						String.valueOf((long) Math.abs(mennyiseg)),
						Formatum.ar(trade.getPrice().toString()),
						Formatum.osszeg(trade.getUnrealizedPL().doubleValue())));
			}
			model.addAttribute("pozicik", pozicik);
		} catch (Exception e) {
			model.addAttribute("hiba", "A nyitott pozíciók lekérdezése nem sikerült. Kérjük, próbálja újra később, vagy ellenőrizze a .env fájlban megadott tokent és számlaazonosítót.");
		}
		return "forex-poz";
	}

}

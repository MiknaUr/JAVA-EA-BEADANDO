package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import com.oanda.v20.order.MarketOrderRequest;
import com.oanda.v20.order.OrderCreateRequest;
import com.oanda.v20.order.OrderCreateResponse;
import com.oanda.v20.primitives.InstrumentName;
import com.oanda.v20.transaction.OrderFillTransaction;
import hu.nje.beadando.model.Instrumentumok;
import hu.nje.beadando.model.NyitasKeres;
import hu.nje.beadando.model.NyitottPozicio;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ForexNyitController {

	private final Context ctx;
	private final AccountID accountId;

	public ForexNyitController(Context ctx, AccountID accountId) {
		this.ctx = ctx;
		this.accountId = accountId;
	}

	@GetMapping("/forex/nyit")
	public String urlap(Model model) {
		model.addAttribute("keres", new NyitasKeres());
		model.addAttribute("instrumentumok", Instrumentumok.LISTA);
		return "forex-nyit";
	}

	@PostMapping("/forex/nyit")
	public String nyitas(@ModelAttribute("keres") NyitasKeres keres, BindingResult eredmeny, Model model) {
		model.addAttribute("instrumentumok", Instrumentumok.LISTA);
		if (eredmeny.hasErrors() || keres.getMennyiseg() == null || keres.getMennyiseg() == 0) {
			model.addAttribute("hiba", "Kérjük, adjon meg egy nullától különböző egész számot mennyiségként.");
			return "forex-nyit";
		}
		if (!Instrumentumok.LISTA.contains(keres.getInstrumentum())) {
			model.addAttribute("hiba", "Kérjük, a listából válasszon instrumentumot.");
			return "forex-nyit";
		}
		try {
			MarketOrderRequest megbizas = new MarketOrderRequest();
			megbizas.setInstrument(new InstrumentName(keres.getInstrumentum()));
			megbizas.setUnits(keres.getMennyiseg());
			OrderCreateRequest request = new OrderCreateRequest(accountId);
			request.setOrder(megbizas);
			OrderCreateResponse valasz = ctx.order.create(request);
			OrderFillTransaction teljesites = valasz.getOrderFillTransaction();
			if (teljesites == null || teljesites.getTradeOpened() == null) {
				boolean zarva = valasz.getOrderCancelTransaction() != null
						&& "MARKET_HALTED".equals(String.valueOf(valasz.getOrderCancelTransaction().getReason()));
				model.addAttribute("hiba", zarva
						? "A devizapiac jelenleg zárva van (hétvégén és ünnepnapokon nincs kereskedés), ezért a pozíció nem nyílt meg. Kérjük, próbálja újra nyitvatartási időben."
						: "Az Oanda nem teljesítette a megbízást. Kérjük, ellenőrizze a mennyiséget, és próbálja újra.");
				return "forex-nyit";
			}
			model.addAttribute("pozicio", new NyitottPozicio(
					teljesites.getTradeOpened().getTradeID().toString(),
					keres.getInstrumentum().replace('_', '/'),
					keres.getMennyiseg() > 0 ? "Long (vétel)" : "Short (eladás)",
					String.valueOf(Math.abs(keres.getMennyiseg())),
					Formatum.ar(teljesites.getPrice().toString())));
		} catch (Exception e) {
			model.addAttribute("hiba", "A pozíció nyitása nem sikerült. Kérjük, próbálja újra később, vagy ellenőrizze a .env fájlban megadott tokent és számlaazonosítót.");
		}
		return "forex-nyit";
	}

}

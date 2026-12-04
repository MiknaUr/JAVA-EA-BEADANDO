package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import com.oanda.v20.pricing.ClientPrice;
import com.oanda.v20.pricing.PricingGetRequest;
import com.oanda.v20.pricing_common.PriceBucket;
import com.oanda.v20.pricing_common.PriceValue;
import hu.nje.beadando.model.AktualisAr;
import hu.nje.beadando.model.InstrumentumKeres;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ForexAktArController {

	private static final List<String> INSTRUMENTUMOK = List.of(
			"EUR_USD", "GBP_USD", "USD_JPY", "USD_CHF", "AUD_USD", "USD_CAD",
			"NZD_USD", "EUR_GBP", "EUR_JPY", "EUR_CHF", "EUR_HUF", "USD_HUF");

	private final Context ctx;
	private final AccountID accountId;

	public ForexAktArController(Context ctx, AccountID accountId) {
		this.ctx = ctx;
		this.accountId = accountId;
	}

	@GetMapping("/forex/aktar")
	public String urlap(Model model) {
		model.addAttribute("keres", new InstrumentumKeres());
		model.addAttribute("instrumentumok", INSTRUMENTUMOK);
		return "forex-aktar";
	}

	@PostMapping("/forex/aktar")
	public String ar(@ModelAttribute("keres") InstrumentumKeres keres, Model model) {
		model.addAttribute("instrumentumok", INSTRUMENTUMOK);
		try {
			PricingGetRequest request = new PricingGetRequest(accountId, List.of(keres.getInstrumentum()));
			ClientPrice ar = ctx.pricing.get(request).getPrices().get(0);
			BigDecimal bid = legjobb(ar.getBids(), ar.getCloseoutBid());
			BigDecimal ask = legjobb(ar.getAsks(), ar.getCloseoutAsk());
			model.addAttribute("ar", new AktualisAr(
					ar.getInstrument().toString().replace('_', '/'),
					Formatum.idopont(ar.getTime().toString()),
					Formatum.ar(bid.toPlainString()),
					Formatum.ar(ask.toPlainString()),
					Formatum.ar(ask.subtract(bid).toPlainString()),
					Boolean.TRUE.equals(ar.getTradeable())));
		} catch (Exception e) {
			model.addAttribute("hiba", "Az aktuális ár lekérdezése nem sikerült. Kérjük, ellenőrizze a .env fájlban megadott tokent és számlaazonosítót.");
		}
		return "forex-aktar";
	}

	private BigDecimal legjobb(List<PriceBucket> ajanlatok, PriceValue tartalek) {
		if (ajanlatok != null && !ajanlatok.isEmpty()) {
			return ajanlatok.get(0).getPrice().bigDecimalValue();
		}
		return tartalek.bigDecimalValue();
	}

}

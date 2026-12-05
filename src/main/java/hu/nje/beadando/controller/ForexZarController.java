package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import com.oanda.v20.trade.TradeClose404RequestException;
import com.oanda.v20.trade.TradeCloseRequest;
import com.oanda.v20.trade.TradeCloseResponse;
import com.oanda.v20.trade.TradeSpecifier;
import com.oanda.v20.transaction.OrderFillTransaction;
import hu.nje.beadando.model.ZarasKeres;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ForexZarController {

	private final Context ctx;
	private final AccountID accountId;

	public ForexZarController(Context ctx, AccountID accountId) {
		this.ctx = ctx;
		this.accountId = accountId;
	}

	@GetMapping("/forex/zar")
	public String urlap(Model model) {
		model.addAttribute("keres", new ZarasKeres());
		return "forex-zar";
	}

	@PostMapping("/forex/zar")
	public String zaras(@ModelAttribute("keres") ZarasKeres keres, BindingResult eredmeny, Model model) {
		if (eredmeny.hasErrors() || keres.getTradeId() == null || keres.getTradeId() <= 0) {
			model.addAttribute("hiba", "Kérjük, pozitív egész számot adjon meg trade azonosítóként.");
			return "forex-zar";
		}
		String tradeId = String.valueOf(keres.getTradeId());
		try {
			TradeCloseResponse valasz = ctx.trade.close(new TradeCloseRequest(accountId, new TradeSpecifier(tradeId)));
			OrderFillTransaction teljesites = valasz.getOrderFillTransaction();
			if (teljesites == null) {
				boolean zarva = valasz.getOrderCancelTransaction() != null
						&& "MARKET_HALTED".equals(String.valueOf(valasz.getOrderCancelTransaction().getReason()));
				model.addAttribute("hiba", zarva
						? "A devizapiac jelenleg zárva van (hétvégén és ünnepnapokon nincs kereskedés), ezért a pozíció nem zárult le. Kérjük, próbálja újra nyitvatartási időben."
						: "Az Oanda nem teljesítette a zárást. Kérjük, próbálja újra később.");
				return "forex-zar";
			}
			model.addAttribute("tradeId", tradeId);
			model.addAttribute("zaroAr", Formatum.ar(teljesites.getPrice().toString()));
			model.addAttribute("eredmeny", Formatum.osszeg(teljesites.getPl().doubleValue()));
		} catch (TradeClose404RequestException e) {
			model.addAttribute("hiba", "Nincs " + tradeId + " azonosítójú nyitott pozíció. Kérjük, ellenőrizze az azonosítót a Forex-Poz menüben.");
		} catch (Exception e) {
			model.addAttribute("hiba", "A pozíció zárása nem sikerült. Kérjük, ellenőrizze az azonosítót, és próbálja újra később.");
		}
		return "forex-zar";
	}

}

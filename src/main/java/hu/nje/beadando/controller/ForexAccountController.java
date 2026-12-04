package hu.nje.beadando.controller;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import com.oanda.v20.account.AccountSummary;
import hu.nje.beadando.util.Formatum;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Controller
public class ForexAccountController {

	private final Context ctx;
	private final AccountID accountId;

	public ForexAccountController(Context ctx, AccountID accountId) {
		this.ctx = ctx;
		this.accountId = accountId;
	}

	@GetMapping("/forex/account")
	public String szamla(Model model) {
		try {
			AccountSummary szamla = ctx.account.summary(accountId).getAccount();
			String deviza = szamla.getCurrency().toString();
			Map<String, String> adatok = new LinkedHashMap<>();
			adatok.put("Számlaazonosító", szamla.getId().toString());
			adatok.put("Név", Objects.toString(szamla.getAlias(), "-"));
			adatok.put("Deviza", deviza);
			adatok.put("Egyenleg", Formatum.osszeg(szamla.getBalance().doubleValue()) + " " + deviza);
			adatok.put("Nettó eszközérték (NAV)", Formatum.osszeg(szamla.getNAV().doubleValue()) + " " + deviza);
			adatok.put("Nem realizált eredmény", Formatum.osszeg(szamla.getUnrealizedPL().doubleValue()) + " " + deviza);
			adatok.put("Realizált eredmény", Formatum.osszeg(szamla.getPl().doubleValue()) + " " + deviza);
			adatok.put("Felhasznált fedezet", Formatum.osszeg(szamla.getMarginUsed().doubleValue()) + " " + deviza);
			adatok.put("Szabad fedezet", Formatum.osszeg(szamla.getMarginAvailable().doubleValue()) + " " + deviza);
			adatok.put("Fedezeti ráta", Formatum.osszeg(szamla.getMarginRate().doubleValue() * 100) + " %");
			adatok.put("Nyitott pozíciók", String.valueOf(szamla.getOpenPositionCount()));
			adatok.put("Nyitott tradek", String.valueOf(szamla.getOpenTradeCount()));
			adatok.put("Függő megbízások", String.valueOf(szamla.getPendingOrderCount()));
			adatok.put("Létrehozva", Formatum.idopont(szamla.getCreatedTime().toString()));
			adatok.put("Utolsó tranzakció azonosítója", szamla.getLastTransactionID().toString());
			model.addAttribute("adatok", adatok);
		} catch (Exception e) {
			model.addAttribute("hiba", "Az Oanda szolgáltatás nem érhető el. Kérjük, ellenőrizze a .env fájlban megadott tokent és számlaazonosítót.");
		}
		return "forex-account";
	}

}

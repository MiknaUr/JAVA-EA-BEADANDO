package hu.nje.beadando.service;

import hu.nje.beadando.model.Arfolyam;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import soapclient.MNBArfolyamServiceSoap;
import soapclient.MNBArfolyamServiceSoapImpl;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MnbService {

	public List<String> getCurrencies() throws Exception {
		NodeList nodes = parse(soap().getCurrencies()).getElementsByTagName("Curr");
		List<String> currencies = new ArrayList<>();
		for (int i = 0; i < nodes.getLength(); i++) {
			String currency = nodes.item(i).getTextContent();
			if (!currency.equals("HUF")) {
				currencies.add(currency);
			}
		}
		return currencies;
	}

	public List<Arfolyam> getExchangeRates(String currency, String startDate, String endDate) throws Exception {
		NodeList days = parse(soap().getExchangeRates(startDate, endDate, currency)).getElementsByTagName("Day");
		List<Arfolyam> rates = new ArrayList<>();
		for (int i = 0; i < days.getLength(); i++) {
			Element day = (Element) days.item(i);
			Element rate = (Element) day.getElementsByTagName("Rate").item(0);
			if (rate != null) {
				rates.add(new Arfolyam(
						LocalDate.parse(day.getAttribute("date")),
						Integer.parseInt(rate.getAttribute("unit")),
						Double.parseDouble(rate.getTextContent().replace(',', '.'))));
			}
		}
		rates.sort(Comparator.comparing(Arfolyam::datum));
		return rates;
	}

	private MNBArfolyamServiceSoap soap() {
		return new MNBArfolyamServiceSoapImpl().getCustomBindingMNBArfolyamServiceSoap();
	}

	private Document parse(String xml) throws Exception {
		return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
	}

}

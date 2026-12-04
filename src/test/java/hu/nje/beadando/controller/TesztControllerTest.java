package hu.nje.beadando.controller;

import hu.nje.beadando.service.TortSzamologep;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(TesztController.class)
@Import(TortSzamologep.class)
class TesztControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("GET /teszt - Az alapértelmezett űrlap betöltése")
	void testUrlap() throws Exception {
		mockMvc.perform(get("/teszt"))
				.andExpect(status().isOk())
				.andExpect(view().name("teszt"))
				.andExpect(model().attributeExists("urlap"))
				.andExpect(model().attribute("urlap", hasProperty("szamlalo1", is(1))))
				.andExpect(model().attribute("urlap", hasProperty("nevezo1", is(2))))
				.andExpect(model().attribute("urlap", hasProperty("szamlalo2", is(1))))
				.andExpect(model().attribute("urlap", hasProperty("nevezo2", is(3))))
				.andExpect(model().attribute("urlap", hasProperty("muvelet", is("osszeadas"))));
	}

	@Test
	@DisplayName("POST /teszt - Sikeres összeadás egyszerűsített eredménnyel")
	void testOsszeadas() throws Exception {
		mockMvc.perform(post("/teszt")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("szamlalo1", "1")
						.param("nevezo1", "2")
						.param("szamlalo2", "1")
						.param("nevezo2", "3")
						.param("muvelet", "osszeadas"))
				.andExpect(status().isOk())
				.andExpect(view().name("teszt"))
				.andExpect(model().attribute("urlap", hasProperty("szamlalo1", is(1))))
				.andExpect(model().attribute("urlap", hasProperty("nevezo2", is(3))))
				.andExpect(model().attribute("eredmeny", is("5/6")))
				.andExpect(model().attribute("tizedes", is("0,8333")))
				.andExpect(model().attribute("jel", is("+")));
	}

	@Test
	@DisplayName("POST /teszt - Sikeres osztás egész eredménnyel")
	void testOsztas() throws Exception {
		mockMvc.perform(post("/teszt")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("szamlalo1", "1")
						.param("nevezo1", "2")
						.param("szamlalo2", "1")
						.param("nevezo2", "4")
						.param("muvelet", "osztas"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("eredmeny", is("2")))
				.andExpect(model().attribute("tizedes", is("2,0000")))
				.andExpect(model().attribute("jel", is(":")));
	}

	@Test
	@DisplayName("POST /teszt - Hibaüzenet nullával való osztásnál")
	void testOsztasNullaval() throws Exception {
		mockMvc.perform(post("/teszt")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("szamlalo1", "3")
						.param("nevezo1", "4")
						.param("szamlalo2", "0")
						.param("nevezo2", "5")
						.param("muvelet", "osztas"))
				.andExpect(status().isOk())
				.andExpect(model().attributeDoesNotExist("eredmeny"))
				.andExpect(model().attribute("hiba", is("Nullával nem lehet osztani!")));
	}

	@Test
	@DisplayName("POST /teszt - Hibaüzenet nulla nevezőnél")
	void testNullaNevezo() throws Exception {
		mockMvc.perform(post("/teszt")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("szamlalo1", "1")
						.param("nevezo1", "0")
						.param("szamlalo2", "1")
						.param("nevezo2", "2")
						.param("muvelet", "szorzas"))
				.andExpect(status().isOk())
				.andExpect(model().attributeDoesNotExist("eredmeny"))
				.andExpect(model().attribute("hiba", is("A nevező nem lehet nulla!")));
	}

}

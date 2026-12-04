package hu.nje.beadando.config;

import com.oanda.v20.Context;
import com.oanda.v20.account.AccountID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OandaConfig {

	@Bean
	public Context oandaContext(@Value("${oanda.url}") String url, @Value("${oanda.token}") String token) {
		return new OandaContext(url, token);
	}

	@Bean
	public AccountID oandaAccountId(@Value("${oanda.account-id}") String accountId) {
		return new AccountID(accountId);
	}

}

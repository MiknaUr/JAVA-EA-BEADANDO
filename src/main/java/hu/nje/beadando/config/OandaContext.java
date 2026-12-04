package hu.nje.beadando.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.oanda.v20.Context;
import com.oanda.v20.primitives.AcceptDatetimeFormat;
import org.apache.http.impl.client.HttpClients;

public class OandaContext extends Context {

	public OandaContext(String url, String token) {
		super(url, token, "", AcceptDatetimeFormat.RFC3339, HttpClients.createDefault());
		this.gson = this.gson.newBuilder()
				.setExclusionStrategies(new ExclusionStrategy() {
					@Override
					public boolean shouldSkipField(FieldAttributes f) {
						return f.getDeclaringClass() == Throwable.class;
					}

					@Override
					public boolean shouldSkipClass(Class<?> clazz) {
						return false;
					}
				})
				.create();
	}

}

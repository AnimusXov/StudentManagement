package com.lh.student.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS settings for the REST API. Allowed origins are read from the
 * {@code app.cors.allowed-origins} property (comma separated).
 */
@Configuration
public class CorsConfiguration implements WebMvcConfigurer {

	private final String[] allowedOrigins;

	public CorsConfiguration(@Value("${app.cors.allowed-origins:}") String[] allowedOrigins) {
		this.allowedOrigins = allowedOrigins;
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		if (allowedOrigins.length == 0) {
			return;
		}
		registry.addMapping("/students/**")
				.allowedOrigins(allowedOrigins)
				.allowedMethods("GET", "POST", "PUT", "DELETE");
	}
}

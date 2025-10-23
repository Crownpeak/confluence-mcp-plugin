package com.crownpeak.firstspirit.modules.example.ai.confluence.configuration;

import com.crownpeak.firstspirit.modules.example.ai.confluence.event.ConfigurationChangedEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.espirit.firstspirit.agency.EventBusAgent;
import de.espirit.firstspirit.agency.PasswordAgent;
import de.espirit.firstspirit.module.ServerEnvironment;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.List;

/**
 * Data class defining the configuration settings to connect to Confluence with.
 *
 * @param baseUrl  The base URL of the Confluence instance, e.g. {@code https://confluence.my-company.org}
 * @param email    The email address to connect to Confluence with
 * @param apiToken The Confluence API Token to use for the connection. This value is automatically encrypted
 *                 using the FirstSpirit {@link PasswordAgent} when writing to disk.
 * @param pages    A list of a pre-defined {@link ConfluencePage} objects to provide use-case-specific information to
 *                 the AI.
 */
public record ConfluenceSettings(
		@NotNull URL baseUrl,
		@NotNull String email,
		@NotNull String apiToken,
		@NotNull List<ConfluencePage> pages
) {

	// The name of the settings file
	private static final String SETTINGS_FILENAME = "confluence-connection-settings.json";

	// The encryption namespace used by the FirstSpirit PasswordAgent
	private static final String ENCRYPTION_NAMESPACE = "fs-ai-function-server-example-confluence";

	// Jackson ObjectMapper for JSON serialization
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	/**
	 * JSON constructor for Jackson deserialization
	 */
	@JsonCreator
	public ConfluenceSettings(
			@JsonProperty("baseUrl") @NotNull String baseURL,
			@JsonProperty("email") @NotNull String email,
			@JsonProperty("apiToken") @NotNull String apiToken,
			@JsonProperty("pages") @NotNull List<ConfluencePage> pages
	) throws MalformedURLException {
		this(new URL(baseURL), email, apiToken, pages);
	}

	/**
	 * Returns a default (empty) settings object.
	 *
	 * @return A new {@link ConfluenceSettings} instance.
	 */
	static @NotNull ConfluenceSettings getDefaults() {
		try {
			return new ConfluenceSettings(new URL("https://"), "", "", List.of());
		} catch (final MalformedURLException e) {
			throw new IllegalStateException("Failed to create default settings", e);
		}
	}

	/**
	 * Loads the {@link ConfluenceSettings} from the given {@link ServerEnvironment}.
	 *
	 * @param env The {@link ServerEnvironment}
	 * @return The {@link ConfluenceSettings}
	 * @throws IOException If an error occurs while loading the settings
	 */
	static @NotNull ConfluenceSettings load(final @NotNull ServerEnvironment env) throws IOException {
		final PasswordAgent passwordAgent = env.getBroker().requireSpecialist(PasswordAgent.TYPE);

		// Load JSON from disk
		try (final InputStream in = env.getConfDir().obtain(SETTINGS_FILENAME).load()) {
			// Deserialize JSON to ConfluenceConnectionSettings
			final ConfluenceSettings settings = OBJECT_MAPPER.readValue(in, ConfluenceSettings.class);

			// Decrypt the API token
			final String decryptedApiToken = passwordAgent.decryptPassword(ENCRYPTION_NAMESPACE, settings.apiToken);

			// Return new instance with decrypted API token
			return new ConfluenceSettings(
					settings.baseUrl,
					settings.email,
					decryptedApiToken,
					settings.pages
			);
		}
	}

	/**
	 * Stores the settings to disk using the given {@link ServerEnvironment}.
	 *
	 * @param env The {@link ServerEnvironment}
	 * @throws IOException If an error occurs while saving the settings
	 */
	void store(final @NotNull ServerEnvironment env) throws IOException {
		final PasswordAgent passwordAgent = env.getBroker().requireSpecialist(PasswordAgent.TYPE);

		// Encrypt the API token
		final String encryptedApiToken = passwordAgent.encryptPassword(ENCRYPTION_NAMESPACE, apiToken);

		// Create new instance with encrypted API token
		final ConfluenceSettings encryptedSettings = new ConfluenceSettings(
				baseUrl,
				email,
				encryptedApiToken,
				pages
		);

		// Write JSON to disk
		try (final OutputStream out = env.getConfDir().obtain(SETTINGS_FILENAME).getOutputStream()) {
			OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValue(out, encryptedSettings);
		}

		// Post event to notify the Function Server Plugin of the configuration change
		final EventBusAgent eventBusAgent = env.getBroker().requireSpecialist(EventBusAgent.TYPE);
		eventBusAgent.post(ConfigurationChangedEvent.BUS_IDENTIFIER, "Configuration Changed");
	}
}

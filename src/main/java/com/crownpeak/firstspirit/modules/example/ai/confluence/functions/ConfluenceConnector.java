package com.crownpeak.firstspirit.modules.example.ai.confluence.functions;

import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceSettings;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceFunctionServerConfigurationService;
import de.espirit.firstspirit.access.ServicesBroker;
import de.espirit.firstspirit.agency.SpecialistsBroker;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

/**
 * Connects to the Confluence REST API to retrieve page contents.
 * Uses HTTP Basic authentication with email and API token.
 */
public class ConfluenceConnector {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfluenceConnector.class);
	private static final Duration HTTP_TIMEOUT = Duration.ofSeconds(15);

	private final @NotNull SpecialistsBroker _broker;
	private final @NotNull HttpClient _httpClient;


	/**
	 * Creates a new Confluence connector.
	 *
	 * @param broker the FirstSpirit specialists broker for accessing services
	 */
	public ConfluenceConnector(final @NotNull SpecialistsBroker broker) {
		_broker = broker;
		_httpClient = HttpClient.newBuilder()
				.connectTimeout(HTTP_TIMEOUT)
				.build();
	}


	/**
	 * Reads the content of a Confluence page through the Confluence REST API.
	 *
	 * @param pageId the Confluence page ID
	 * @return the page content as JSON string
	 * @throws IOException If the page cannot be retrieved or connection fails
	 */
	public @NotNull Serializable readPageContents(final @NotNull String pageId) throws IOException {
		LOGGER.debug("Reading page content for pageId: '{}'", pageId);

		// Construct the Confluence URL from the stored settings
		final ConfluenceSettings settings = getSettings();
		final URI confluenceUrl = constructConfluenceUri(settings, pageId);

		// Create and send HTTP request using HttpClient
		final HttpRequest request = createHttpRequest(settings, confluenceUrl);
		final HttpResponse<String> response;
		try {
			response = _httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (final InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("HTTP Request interrupted while fetching page " + pageId, e);
		}

		final int statusCode = response.statusCode();
		if (statusCode == HttpURLConnection.HTTP_OK) {
			return response.body();
		} else {
			throw new IOException("Unable to fetch page " + pageId + ". HTTP response code: " + statusCode);
		}
	}


	/**
	 * Retrieves the connection settings from the module configuration.
	 */
	private @NotNull ConfluenceSettings getSettings() throws IOException {
		final ServicesBroker servicesBroker = _broker.requireSpecialist(ServicesBroker.TYPE);
		final ConfluenceFunctionServerConfigurationService configurationService = servicesBroker.getService(ConfluenceFunctionServerConfigurationService.class);
		return configurationService.getSettings();
	}


	private @NotNull URI constructConfluenceUri(
			final @NotNull ConfluenceSettings settings,
			final @NotNull String pageId
	) throws IOException {
		try {
			final URI baseUri = settings.baseUrl().toURI();
			return baseUri.resolve("rest/api/content/" + pageId + "?expand=body.storage");
		} catch (final URISyntaxException e) {
			throw new IOException("Failed to construct Jira API URL", e);
		}
	}


	private static @NotNull HttpRequest createHttpRequest(
			final @NotNull ConfluenceSettings settings,
			final @NotNull URI uri
	) {
		// Create authorization
		final String auth = settings.email() + ':' + settings.apiToken();
		final String authEncoded = Base64.getEncoder().encodeToString(auth.getBytes());

		// Create HttpRequest
		return HttpRequest.newBuilder(uri)
				.timeout(HTTP_TIMEOUT)
				.header("Authorization", "Basic " + authEncoded)
				.header("Content-Type", "application/json")
				.header("Accept", "application/json")
				.GET()
				.build();
	}
}

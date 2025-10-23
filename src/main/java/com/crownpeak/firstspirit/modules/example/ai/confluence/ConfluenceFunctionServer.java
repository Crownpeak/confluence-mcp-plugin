package com.crownpeak.firstspirit.modules.example.ai.confluence;

import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceFunctionServerConfigurationService;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluencePage;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceSettings;
import com.crownpeak.firstspirit.modules.example.ai.confluence.functions.GetPageByIdFunction;
import com.crownpeak.firstspirit.modules.example.ai.confluence.functions.GetPageForUseCaseFunction;
import de.espirit.firstspirit.access.ServicesBroker;
import de.espirit.firstspirit.agency.SpecialistsBroker;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServer;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * The {@link ConfluenceFunctionServer} defines the {@link Function functions}
 * to be registered with the FirstSpirit AI. The {@link #perform(GenerativeAIFunctionServerCall)}
 * function is called by FirstSpirit to execute a function call.
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class ConfluenceFunctionServer implements GenerativeAIFunctionServer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfluenceFunctionServer.class);

	private final SpecialistsBroker _broker;
	private final Map<String, RegisteredFunction> _registeredFunctions;


	public ConfluenceFunctionServer(final @NotNull SpecialistsBroker broker) {
		_broker = broker;
		_registeredFunctions = registerFunctions();
	}


	/**
	 * Creates and registers the available functions in this module. The list is static and does not change after
	 * being initialized.
	 *
	 * @return A map associating the function name to the {@link RegisteredFunction} to retrieve the function later.
	 */
	private @NotNull Map<String, RegisteredFunction> registerFunctions() {
		LOGGER.info("Registering Functions...");
		final ArrayList<RegisteredFunction> functions = new ArrayList<>();

		// Add functions defined by the module
		functions.add(new GetPageByIdFunction(_broker));

		// Add functions defined by the Confluence pages configured in this module
		functions.addAll(getConfluencePageFunctions());

		// Remember each function's name to retrieve it later
		return functions.stream().collect(Collectors.toMap(fun -> fun.getFunction().getName(), fun -> fun));
	}


	/**
	 * Obtains a list of Confluence Page functions from the module configuration.
	 *
	 * @return A list of Confluence Page functions
	 */
	private @NotNull List<RegisteredFunction> getConfluencePageFunctions() {
		LOGGER.info("Reading Confluence Page functions...");
		final ArrayList<RegisteredFunction> functions = new ArrayList<>();
		try {
			final ConfluenceSettings settings = getSettings();
			for (final ConfluencePage page : settings.pages()) {
				functions.add(new GetPageForUseCaseFunction(_broker, page));
			}
			LOGGER.info("Got {} Confluence Page functions:\n{}", functions.size(), functions.stream().map(s -> "\t-" + s.getFunction().getName() + '\n').toList());
		} catch (final IOException e) {
			LOGGER.error("Error loading Confluence Page functions - {}", e.getMessage(), e);
		}

		return functions;
	}


	/**
	 * Fetches the {@link ConfluenceSettings} for the given context.
	 *
	 * @return The {@link ConfluenceSettings}
	 * @throws IOException If an error occurs loading the settings
	 */
	private @NotNull ConfluenceSettings getSettings() throws IOException {
		final ServicesBroker servicesBroker = _broker.requireSpecialist(ServicesBroker.TYPE);
		final ConfluenceFunctionServerConfigurationService configurationService = servicesBroker.getService(ConfluenceFunctionServerConfigurationService.class);
		return configurationService.getSettings();
	}


	/**
	 * Returns the name of the {@link ConfluenceFunctionServer}
	 *
	 * @return The plugin name
	 */
	@Override
	public @NotNull String getName() {
		return "confluence-example";
	}


	/**
	 * Returns all available functions.
	 *
	 * @return The list of available functions.
	 */
	@Override
	public @NotNull List<Function> getFunctions() {
		return _registeredFunctions.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(fun -> fun.getValue().getFunction())
				.toList();
	}


	/**
	 * Performs a {@link GenerativeAIFunctionServerCall} for a registered function.
	 *
	 * @param call The {@link GenerativeAIFunctionServerCall} containing the function and the arguments for the function call.
	 * @return The result of the function call, or {@code null}, if the function was not found.
	 * @throws IOException If an error occurs while executing the function.
	 */
	@Override
	public @Nullable Serializable perform(final @NotNull GenerativeAIFunctionServerCall call) throws IOException {
		// Retrieve the function we registered previously. If not present, we return null.
		final String functionName = call.getFunction().getName();
		final RegisteredFunction registeredFunction = _registeredFunctions.get(functionName);
		if (registeredFunction == null) {
			LOGGER.warn("Function '{}' not found!", functionName);
			return null;
		}
		try {
			// Attempt to execute the function
			LOGGER.debug("Executing function '{}'", functionName);
			return registeredFunction.perform(call);
		} catch (final Exception e) {
			// Exceptions are wrapped in java.io.IOException, indicating to FirstSpirit that the function call failed
			LOGGER.error("Error executing function '{}' - {}", functionName, e.getMessage(), e);
			throw new IOException(e.getMessage(), e);
		}
	}


	/**
	 * Optionally tears down the {@link ConfluenceFunctionServer} and releases any held resources.
	 */
	@Override
	public void close() {
		// Nothing to do
	}
}

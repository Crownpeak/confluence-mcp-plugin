package com.crownpeak.firstspirit.modules.example.ai.confluence;

import com.crownpeak.firstspirit.modules.example.ai.confluence.event.ConfigurationChangedEvent;
import com.espirit.moddev.components.annotations.PublicComponent;
import de.espirit.firstspirit.access.BaseContext;
import de.espirit.firstspirit.agency.EventBusAgent;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerHost;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

/**
 * The main entry point for the Confluence AI Function Server module.
 * <p>
 * This plugin registers AI functions that allow FirstSpirit to interact with Confluence.
 * It listens for configuration changes and automatically reloads the function server when needed.
 * <p>
 * Thread-safety: This class is designed to handle concurrent configuration change events safely.
 */
@PublicComponent(
		name = "ConfluenceExampleFunctionServerPlugin",
		displayName = "Confluence | Function Server Plugin"
)
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class ConfluenceFunctionServerPlugin implements GenerativeAIFunctionServerPlugin {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfluenceFunctionServerPlugin.class);
	
	private BaseContext _context;
	private @Nullable GenerativeAIFunctionServerHost _host;
	private @Nullable ConfluenceFunctionServer _functionServer;

	private final Object _lock = new Object();

	/**
	 * When the Confluence connection settings change, this listener is executed by the FirstSpirit
	 * {@link EventBusAgent}. Events may be executed concurrently and thus require synchronization.
	 * <p/>
	 * Note that we use java.lang.String instead of a custom type as the payload here to avoid class loading
	 * incompatibilities when reloading the module on the server.
	 */
	private final Consumer<String> _configurationChangedEventListener = str -> {
		LOGGER.info("Configuration change detected, reloading function server...");
		synchronized (_lock) {
			unregisterFunctionServer();
			if (_host != null) {
				registerFunctionServer(_host);
			}
		}
	};


	/**
	 * Called when the plugin is first loaded by FirstSpirit.
	 * Initializes the plugin with the provided context and registers the configuration change listener.
	 *
	 * @param baseContext The FirstSpirit context providing access to specialists
	 */
	@Override
	public void setUp(final @NotNull BaseContext baseContext) {
		_context = baseContext;
		_context.logInfo("Setting up ConfluenceFunctionServerPlugin...");

		// Register a ConfigurationChangedEvent to reload the function server with new pages
		final EventBusAgent eventBusAgent = _context.requireSpecialist(EventBusAgent.TYPE);
		eventBusAgent.register(ConfigurationChangedEvent.BUS_IDENTIFIER, _configurationChangedEventListener);
	}


	/**
	 * Called when the plugin is being shut down.
	 */
	@Override
	public void tearDown() {
		_context.logInfo("Tearing down ConfluenceFunctionServerPlugin...");

		// Unregister ConfigurationChangedEvent
		final EventBusAgent eventBusAgent = _context.requireSpecialist(EventBusAgent.TYPE);
		eventBusAgent.unregister(ConfigurationChangedEvent.BUS_IDENTIFIER, _configurationChangedEventListener);
	}


	/**
	 * Registers the function server with FirstSpirit AI.
	 * Called by FirstSpirit after {@link #setUp(BaseContext)}.
	 *
	 * @param host The host used to register AI function servers
	 */
	@Override
	public void init(final @NotNull GenerativeAIFunctionServerHost host) {
		LOGGER.info("Initializing ConfluenceFunctionServerPlugin...");
		synchronized (_lock) {
			registerFunctionServer(host);
		}
		LOGGER.info("ConfluenceFunctionServerPlugin successfully initialized...");
	}


	/**
	 * Creates and registers a new function server instance.
	 * <p>
	 * Note: This method must be called while holding {@link #_lock}.
	 *
	 * @param host The host to register the function server with
	 */
	private void registerFunctionServer(final @NotNull GenerativeAIFunctionServerHost host) {
		LOGGER.info("Registering new function server...");
		_host = host;
		_functionServer = new ConfluenceFunctionServer(_context);
		_host.register(_functionServer);
		LOGGER.info("Function server registered successfully.");
	}

	/**
	 * Unregisters the currently active function server, if one exists.
	 * <p>
	 * Note: This method must be called while holding {@link #_lock}.
	 */
	private void unregisterFunctionServer() {
		if (_host != null && _functionServer != null) {
			LOGGER.info("Unregistering old function server...");
			_host.unregister(_functionServer);
			_functionServer = null;
			LOGGER.info("Function server unregistered successfully.");
		}
	}
}
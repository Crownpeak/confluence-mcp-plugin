package com.crownpeak.firstspirit.modules.example.ai.confluence.configuration;

import com.espirit.moddev.components.annotations.ServiceComponent;
import de.espirit.firstspirit.module.ServerEnvironment;
import de.espirit.firstspirit.module.Service;
import de.espirit.firstspirit.module.ServiceProxy;
import de.espirit.firstspirit.module.descriptor.ServiceDescriptor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@ServiceComponent(
		name = "ConfluenceExampleFunctionServerConfigurationService",
		displayName = "Confluence | Function Server Configuration Service",
		configurable = ConfluenceFunctionServerConfiguration.class
)
public class ConfluenceFunctionServerConfigurationServiceImpl implements ConfluenceFunctionServerConfigurationService, Service<ConfluenceFunctionServerConfigurationService> {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfluenceFunctionServerConfigurationServiceImpl.class);

	private boolean _started = false;
	private ServerEnvironment _env;

	@Override
	public @NotNull ConfluenceSettings getSettings() throws IOException {
		return ConfluenceSettings.load(_env);
	}


	@Override
	public void start() {
		_started = true;
	}


	@Override
	public void stop() {
		_started = false;
	}


	@Override
	public boolean isRunning() {
		return _started;
	}


	@Override
	public @NotNull Class<? extends ConfluenceFunctionServerConfigurationService> getServiceInterface() {
		return ConfluenceFunctionServerConfigurationService.class;
	}


	@Override
	public @Nullable Class<? extends ServiceProxy<ConfluenceFunctionServerConfigurationService>> getProxyClass() {
		return null;
	}


	@Override
	public void init(final ServiceDescriptor serviceDescriptor, final ServerEnvironment env) {
		_env = env;
	}


	@Override
	public void installed() {
		// Write the default settings to disk
		try {
			ConfluenceSettings.getDefaults().store(_env);
		} catch (final IOException e) {
			LOGGER.error("Could not store Confluence Connection settings - {}", e.getMessage(), e);
		}
	}


	@Override
	public void uninstalling() {
		// Nothing to do
	}


	@Override
	public void updated(final String oldVersionString) {
		// Nothing to do
	}
}

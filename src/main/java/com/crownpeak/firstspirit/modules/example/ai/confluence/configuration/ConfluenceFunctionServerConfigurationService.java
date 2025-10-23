package com.crownpeak.firstspirit.modules.example.ai.confluence.configuration;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * Interface defining the service to obtain the {@link ConfluenceSettings}.
 */
public interface ConfluenceFunctionServerConfigurationService {

	/**
	 * Loads the {@link ConfluenceSettings}.
	 *
	 * @return The {@link ConfluenceSettings}.
	 * @throws IOException If an error occurred loading the settings.
	 */
	@NotNull ConfluenceSettings getSettings() throws IOException;

}

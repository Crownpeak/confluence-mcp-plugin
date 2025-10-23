package com.crownpeak.firstspirit.modules.example.ai.confluence.functions;

import com.crownpeak.firstspirit.modules.example.ai.confluence.RegisteredFunction;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceSettings;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluencePage;
import de.espirit.firstspirit.agency.SpecialistsBroker;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

/**
 * The {@link GetPageForUseCaseFunction} fetches the contents of a Confluence page defined
 * in the module configuration. The information from these pages can be used by the prompt
 * to serve specific use-cases, e.g., a "style-guidelines" page can be used to provide
 * style guidelines to the AI prompt. For every defined {@link ConfluencePage}, a matching
 * {@link GetPageForUseCaseFunction} is dynamically created and provided to the AI.
 *
 * @see ConfluenceSettings
 * @see ConfluencePage
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class GetPageForUseCaseFunction implements RegisteredFunction {

	private final @NotNull ConfluencePage _page;
	private final @NotNull SpecialistsBroker _broker;

	public GetPageForUseCaseFunction(final @NotNull SpecialistsBroker broker, final @NotNull ConfluencePage page) {
		_broker = broker;
		_page = page;
	}


	@Override
	public @NotNull Function getFunction() {
		// Define a function from the given ConfluencePage
		return Function.builder()
				.name(_page.functionName())
				.description(_page.description())
				.create();
	}


	@Override
	public @NotNull Serializable perform(final @NotNull GenerativeAIFunctionServerCall functionCall) throws Exception {
		// Return the page contents for the page
		final ConfluenceConnector connector = new ConfluenceConnector(_broker);
		return connector.readPageContents(_page.id());
	}

}
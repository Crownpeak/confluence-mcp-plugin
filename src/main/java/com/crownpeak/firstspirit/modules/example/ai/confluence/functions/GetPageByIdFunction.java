package com.crownpeak.firstspirit.modules.example.ai.confluence.functions;

import com.crownpeak.firstspirit.modules.example.ai.confluence.RegisteredFunction;
import com.crownpeak.firstspirit.modules.example.ai.confluence.configuration.ConfluenceSettings;
import de.espirit.firstspirit.agency.SpecialistsBroker;
import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import de.espirit.firstspirit.ai.dto.FunctionParameter;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

/**
 * The {@link GetPageByIdFunction} fetches the contents of a Confluence Page by its numeric ID
 * (e.g., 1806729260) by querying the Confluence REST API. The necessary credentials are read from
 * {@link ConfluenceSettings}.
 * The returned data is a JSON object containing the page contents. For simplicity, we pass on
 * the JSON object as-is t the FirstSpirit AI and let the AI extract the information that it needs.
 * This function can be used to answer prompts like:
 * <ul>
 * 	<li>"Summarize the contents of page 1806729338"
 * 	<li>"Which space is page 2848522241 located in?"</li>
 * </ul>
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public class GetPageByIdFunction implements RegisteredFunction {

	private final @NotNull SpecialistsBroker _broker;

	public GetPageByIdFunction(final @NotNull SpecialistsBroker broker) {
		_broker = broker;
	}

	@Override
	public @NotNull Function getFunction() {
		// Define the parameter 'pageId'
		final FunctionParameter pageIdParameter = FunctionParameter.builder()
				.name("pageId")
				.description("The ID of the page in Confluence")
				.required(true)
				.type("string")
				.create();

		// Return the function definition
		return Function.builder()
				.name("getPageContent")
				.description("Fetches the content of a page in Confluence")
				.addParameter(pageIdParameter)
				.create();
	}


	@Override
	public @NotNull Serializable perform(final @NotNull GenerativeAIFunctionServerCall functionCall) throws Exception {
		// Fetch the parameter 'pageId' we defined above. We must ensure it is actually present before continuing.
		final String pageId = functionCall.getArguments().getString("pageId").orElseThrow(
				() -> new RuntimeException("Missing argument 'pageId' for AI function call 'getPageContent'!")
		);

		// Read the page contents for the given ID from Confluence
		final ConfluenceConnector confluenceConnector = new ConfluenceConnector(_broker);
		return confluenceConnector.readPageContents(pageId);
	}

}
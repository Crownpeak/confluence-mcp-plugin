package com.crownpeak.firstspirit.modules.example.ai.confluence.configuration;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a Confluence page that can be accessed by an AI agent as a callable function.
 * For example, a "Style Guidelines" page can be configured to provide writing standards to the AI.
 *
 * @param id           The Confluence page ID (e.g., "1806729815")
 * @param functionName The function name for AI access (e.g., "style-guidelines")
 * @param description  The function description (e.g., "Provides mandatory style guidelines for writing text")
 */
public record ConfluencePage(
		@NotNull String id,
		@NotNull String functionName,
		@NotNull String description
) {
}

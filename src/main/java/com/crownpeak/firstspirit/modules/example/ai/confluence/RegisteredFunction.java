package com.crownpeak.firstspirit.modules.example.ai.confluence;

import de.espirit.firstspirit.ai.GenerativeAIFunctionServerCall;
import de.espirit.firstspirit.ai.dto.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;

/**
 * A {@link RegisteredFunction} is used by this module to bind a {@link Function} definition
 * to a concrete implementation class. See the implementations of this interface to see concrete
 * examples for how functions are defined and called.
 */
@SuppressWarnings("UnstableApiUsage") /* Uses experimental FirstSpirit API */
public interface RegisteredFunction {

	/**
	 * Returns the {@link Function} to be registered with FirstSpirit.
	 *
	 * @return A new {@link Function}
	 */
	@NotNull Function getFunction();

	/**
	 * Performs the function with the provided {@link GenerativeAIFunctionServerCall}.
	 *
	 * @param functionCall The {@link GenerativeAIFunctionServerCall}
	 * @return The result of the function call. Can optionally be {@code null}.
	 */
	@Nullable Serializable perform(@NotNull GenerativeAIFunctionServerCall functionCall) throws Exception;

}

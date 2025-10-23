package com.crownpeak.firstspirit.modules.example.ai.confluence.event;

import de.espirit.firstspirit.agency.EventBusAgent;
import de.espirit.firstspirit.event.BusIdentifier;

/**
 * This class allows listening to configuration changes using the FirstSpirit {@link EventBusAgent}.
 */
public final class ConfigurationChangedEvent {

	private ConfigurationChangedEvent() {
		// Static class; No Instances
	}

	/**
	 * The {@link BusIdentifier} for Configuration Events
	 */
	public static BusIdentifier<String> BUS_IDENTIFIER = EventBusAgent.createBusIdentifier(
			"com.crownpeak.firstspirit.modules.example.ai.confluence",
			String.class
	);

}

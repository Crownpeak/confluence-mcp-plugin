package com.crownpeak.firstspirit.modules.example.ai.confluence.configuration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.espirit.firstspirit.module.Configuration;
import de.espirit.firstspirit.module.ServerEnvironment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Set;

/**
 * Configuration GUI for {@link ConfluenceSettings}.
 */
public class ConfluenceFunctionServerConfiguration implements Configuration<ServerEnvironment> {

	private static final Logger LOGGER = LoggerFactory.getLogger(ConfluenceFunctionServerConfiguration.class);
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
	public static final TypeReference<List<ConfluencePage>> PAGE_TYPE_REF = new TypeReference<>() {
	};

	private ServerEnvironment _env;
	private ConfluenceSettings _settings;

	private JPanel _panel;
	private JTextField _baseUrl;
	private JTextField _email;
	private JPasswordField _apiToken;
	private JTextArea _confluencePages;


	@Override
	public boolean hasGui() {
		return true;
	}


	@Override
	public @NotNull JComponent getGui(final Frame frame) {
		// If we already created the GUI previously, return it
		if (_panel != null) {
			return _panel;
		}

		// Create a new Panel
		_panel = new JPanel();
		final GroupLayout layout = new GroupLayout(_panel);
		layout.setAutoCreateGaps(true);
		layout.setAutoCreateContainerGaps(true);
		_panel.setLayout(layout);

		// Create text field for the Confluence Base URL
		final JLabel baseUrlLabel = new JLabel("Confluence URL");
		_baseUrl = new JTextField();
		_baseUrl.setText(_settings.baseUrl().toExternalForm());
		_baseUrl.setMinimumSize(new Dimension(300, 12));
		_baseUrl.setToolTipText("The base URL of your Confluence instance, e.g. https://confluence.my-org.com");

		// Create text field for the user email
		final JLabel emailLabel = new JLabel("Email Address");
		_email = new JTextField();
		_email.setText(_settings.email());
		_email.setMinimumSize(new Dimension(300, 12));
		_email.setToolTipText("Email address used for authentication.");

		// Create text field for the Confluence API Token
		final JLabel apiTokenLabel = new JLabel("API Token");
		_apiToken = new JPasswordField();
		_apiToken.setText(_settings.apiToken());
		_apiToken.setMinimumSize(new Dimension(300, 12));
		_apiToken.setToolTipText("An API token used for authentication.");

		// Create text area for Confluence Pages
		final JLabel pagesLabel = new JLabel("Confluence Pages (JSON)");
		_confluencePages = new JTextArea(10, 40);
		_confluencePages.setFont(new Font("Monospaced", Font.PLAIN, 12));
		_confluencePages.setLineWrap(false);
		_confluencePages.setToolTipText("<html>A List of Confluence pages that provide specific information to a prompt, e.g., a style guide or a glossary.<br/>The list is given by a JSON array containing JSON objects of the form:<pre>{\n\t\"id\": string,\n\t\"functionName\": string,\n\t\"description\": string\n}</pre></html>");
		try {
			_confluencePages.setText(OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(_settings.pages()));
		} catch (final IOException e) {
			LOGGER.error("Could not serialize pages to JSON - {}", e.getMessage(), e);
			_confluencePages.setText("[\n\n]");
		}
		final JScrollPane pagesScrollPane = new JScrollPane(_confluencePages);
		pagesScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		pagesScrollPane.setMinimumSize(new Dimension(300, 150));

		// Set layout and return the new panel
		layout.setHorizontalGroup(layout.createSequentialGroup()
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
						.addComponent(baseUrlLabel)
						.addComponent(emailLabel)
						.addComponent(apiTokenLabel)
						.addComponent(pagesLabel))
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
						.addComponent(_baseUrl)
						.addComponent(_email)
						.addComponent(_apiToken)
						.addComponent(pagesScrollPane)));

		layout.setVerticalGroup(layout.createSequentialGroup()
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
						.addComponent(baseUrlLabel)
						.addComponent(_baseUrl))
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
						.addComponent(emailLabel)
						.addComponent(_email))
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
						.addComponent(apiTokenLabel)
						.addComponent(_apiToken))
				.addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
						.addComponent(pagesLabel)
						.addComponent(pagesScrollPane)));

		return _panel;
	}


	/**
	 * Loads the settings for the GUI. If an error occurs, we fall-back to an empty settings object.
	 */
	@Override
	public void load() {
		try {
			_settings = ConfluenceSettings.load(_env);
		} catch (final IOException e) {
			LOGGER.warn("Could not load Confluence Connection settings - {}", e.getMessage(), e);
			_settings = ConfluenceSettings.getDefaults();
		}
	}


	/**
	 * Writes the GUI values into the text field and stores the settings to disk
	 */
	@Override
	public void store() {
		try {
			_settings = new ConfluenceSettings(
					new URL(_baseUrl.getText()),
					_email.getText(),
					new String(_apiToken.getPassword()),
					OBJECT_MAPPER.readValue(_confluencePages.getText(), PAGE_TYPE_REF)
			);
			_settings.store(_env);
		} catch (final IOException e) {
			LOGGER.error("Could not store settings  - {}", e.getMessage(), e);
			JOptionPane.showMessageDialog(_panel, "Could not store settings: " + e.getMessage(), "Configuration Error", JOptionPane.ERROR_MESSAGE);
		}
	}


	@Override
	public Set<String> getParameterNames() {
		// Not needed
		return Set.of();
	}


	@Override
	public @Nullable String getParameter(final String name) {
		// Not needed
		return null;
	}


	@Override
	public void init(final String moduleName, final String componentName, final ServerEnvironment env) {
		_env = env;
	}


	@Override
	public ServerEnvironment getEnvironment() {
		return _env;
	}
}

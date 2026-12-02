/* HEADER */
package com.identity4j.connector.flatfile;

import java.nio.file.Path;
import java.util.Map;

import com.identity4j.connector.Connector;
import com.identity4j.util.MultiMap;

public final class FlatFileConfiguration extends AbstractFlatFileConfiguration {

	public FlatFileConfiguration(Path file) {
		this(MultiMap.fromMapSingle(Map.of(KEY_FILENAME, file.toString())));
	}

	public FlatFileConfiguration(MultiMap configurationParameters) {
		super(configurationParameters);
	}

	@Override
	public Class<? extends Connector<?>> getConnectorClass() {
		return FlatFileConnector.class;
	}

	@Override
	public String getUsernameHint() {
		return null;
	}

	@Override
	public String getHostnameHint() {
		return null;
	}
}
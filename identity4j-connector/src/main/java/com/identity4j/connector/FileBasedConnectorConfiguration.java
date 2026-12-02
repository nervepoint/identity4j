/* HEADER */
package com.identity4j.connector;

import java.nio.file.Path;

import com.identity4j.util.MultiMap;

public abstract class FileBasedConnectorConfiguration extends AbstractConnectorConfiguration  {

    public abstract Path getFile();

	protected FileBasedConnectorConfiguration(MultiMap configurationParameters) {
		super(configurationParameters);
	}
}
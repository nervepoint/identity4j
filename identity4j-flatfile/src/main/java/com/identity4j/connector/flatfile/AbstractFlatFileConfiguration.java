/* HEADER */
package com.identity4j.connector.flatfile;

import java.nio.file.Path;
import java.nio.file.Paths;

import com.identity4j.connector.FileBasedConnectorConfiguration;

/*
 * #%L
 * Identity4J Flat File
 * %%
 * Copyright (C) 2013 - 2017 LogonBox
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 * 
 * You should have received a copy of the GNU General Lesser Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-3.0.html>.
 * #L%
 */


import com.identity4j.util.MultiMap;
import com.identity4j.util.StringUtil;

public abstract class AbstractFlatFileConfiguration extends FileBasedConnectorConfiguration {
    public static final String KEY_FILENAME = "fileName";
    public static final String KEY_FIELD_SEPARATOR = "fieldSeparator";
    public static final String KEY_CHARSET = "charset";
    public static final String KEY_ESCAPE_CHARACTER = "escapeCharacter";
    public static final String KEY_KEY_FIELD_INDEX = "keyFieldIndex";
    public static final String KEY_GUID_FIELD_INDEX = "guidFieldIndex";
    public static final String KEY_FULL_NAME_FIELD_INDEX = "fullNameFieldIndex";
    public static final String KEY_PASSWORD_FIELD_INDEX = "passwordFieldIndex";
    public static final String KEY_IDENTITY_PASSWORD_ENCODING = "identityPasswordEncoding";

    public AbstractFlatFileConfiguration(MultiMap configurationParameters) {
        super(configurationParameters);
    }

    /**
     * The type of password encoding used for this directory.
     * 
     * @return password encoding type
     */
    public final String getIdentityPasswordEncoding() {
        return getConfigurationParameters().getStringOrFail(KEY_IDENTITY_PASSWORD_ENCODING);
    }

    public char getEscapeCharacter() {
        String val = getConfigurationParameters().getString(KEY_ESCAPE_CHARACTER);
        return StringUtil.isNullOrEmpty(val) ? (char) -1 : val.charAt(0);
    }

    public char getFieldSeparator() {
        String val = getConfigurationParameters().getString(KEY_FIELD_SEPARATOR);
        return StringUtil.isNullOrEmpty(val) ? ',' : val.charAt(0);
    }
    
    public void setFieldSeparator(char separator) {
		getConfigurationParameters().set(KEY_FIELD_SEPARATOR, String.valueOf(separator));
	}

    public String getCharset() {
        return getConfigurationParameters().getStringOrDefault(KEY_CHARSET, "UTF-8");
    }
    
    public final void setIdentityPasswordEncoding(String encoding) {
        getConfigurationParameters().set(KEY_IDENTITY_PASSWORD_ENCODING, encoding);
    }

    public int getKeyFieldIndex() {
        return getConfigurationParameters().getIntegerOrDefault(KEY_KEY_FIELD_INDEX, 0);
    }

    public int getGuidFieldIndex() {
        return getConfigurationParameters().getIntegerOrDefault(KEY_GUID_FIELD_INDEX, -1);
    }

    public int getFullNameFieldIndex() {
        return getConfigurationParameters().getIntegerOrDefault(KEY_FULL_NAME_FIELD_INDEX, -1);
    }

    public int getPasswordFieldIndex() {
        return getConfigurationParameters().getIntegerOrDefault(KEY_PASSWORD_FIELD_INDEX, getDefaultPasswordFieldIndex());
    }

    public void setKeyFieldIndex(int index) {
        getConfigurationParameters().set(KEY_KEY_FIELD_INDEX, String.valueOf(index));
    }

    public void setGuidFieldIndex(int index) {
        getConfigurationParameters().set(KEY_GUID_FIELD_INDEX, String.valueOf(index));
    }

    public void setFullNameFieldIndex(int index) {
        getConfigurationParameters().set(KEY_FULL_NAME_FIELD_INDEX, String.valueOf(index));
    }

    public void setPasswordFieldIndex(int index) {
        getConfigurationParameters().set(KEY_PASSWORD_FIELD_INDEX, String.valueOf(index));
    }

    protected int getDefaultPasswordFieldIndex() {
    	// Subclasses that provided a specialised implementation of a flat file connector MUST override this method to provide a default password field index if they support passwords.
		return -1;
	}

	@Override
    public Path getFile() {
		/* TODO - This should be a Path object, but the configuration parameters are stored as strings. We need to convert the string to a Path object. 
		 * Resolve this when all connector configuration is turned  into proper immutable builders */
        return Paths.get(getConfigurationParameters().getString(KEY_FILENAME));
    }
}
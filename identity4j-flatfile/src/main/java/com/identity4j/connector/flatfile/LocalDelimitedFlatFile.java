package com.identity4j.connector.flatfile;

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

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class LocalDelimitedFlatFile extends DelimitedFlatFile {

    private Path file;
    private String charsetName;
    private long lastModified;

    public LocalDelimitedFlatFile(Path file, String charsetName) {
        super();
        this.file = file;
        this.charsetName = charsetName;
    }

    @Override
    public void clear() {
        lastModified = -1;
        super.clear();
    }

    public boolean isStale() {
        try {
            return Files.exists(file) && Files.getLastModifiedTime(file).toInstant().toEpochMilli()  != lastModified;
        } catch (IOException e) {
            return false;
        }
    }

    public void load() throws IOException {
        if (!Files.exists(file)) {
            throw new FileNotFoundException(file.getFileName().toString());
        }
        try (InputStream in = Files.newInputStream(file)) {
            load(in, charsetName);
        }
        lastModified = Files.getLastModifiedTime(file).toInstant().toEpochMilli();
    }

    public Path getFile() {
        return file;
    }

    public void reloadIfStale() throws IOException {
        if (isStale()) {
            load();
        }
    }

    @Override
    protected void writeRows(List<List<String>> rows, boolean append) throws IOException {
        if (!Files.exists(file)) {
            throw new FileNotFoundException(file.getFileName().toString());
        }
        try(OutputStream output = Files.newOutputStream(file, append ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING)) {
            for (List<String> row : rows) {
                write(output, row, charsetName);
            }
        }
        lastModified = Files.getLastModifiedTime(file).toInstant().toEpochMilli();
    }
}
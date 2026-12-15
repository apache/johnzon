/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.johnzon.site;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

final class Releases {
    private static final String DOWNLOADS = "https://downloads.apache.org/johnzon/";

    private Releases() {
        // Utility class
    }

    static Map<String, String> detect(final Path target) throws IOException {
        final Map<String, String> versions = published();
        final String current = versions.get("release");
        Files.write(target.resolve("releases.properties"), List.of(
                "release=" + current, "legacy=" + versions.get("legacy"), "tag=v" + current));
        return versions;
    }

    static Map<String, String> read(final Path file) throws IOException {
        final Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        }
        final String current = properties.getProperty("release", "");
        final String legacy = properties.getProperty("legacy", "");
        if (!current.matches("2\\.\\d+\\.\\d+") || !legacy.matches("1\\.\\d+\\.\\d+")) {
            throw new IOException("Expected a published 2.x and 1.x version in " + file);
        }
        return Map.of("release", current, "legacy", legacy);
    }

    private static Map<String, String> published() throws IOException {
        final String index = listing("");
        final String current = latest(index, 2);
        final String legacy = latest(index, 1);
        for (final String version : List.of(current, legacy)) {
            verifyFiles(version, listing("johnzon-" + version + "/"));
        }
        return Map.of("release", current, "legacy", legacy);
    }

    private static List<String> archives(final String version) {
        return List.of("apache-johnzon-" + version + "-bin.zip", "johnzon-" + version + "-source-release.zip");
    }

    static List<Map<String, String>> downloads(final String version) {
        final String directory = "johnzon-" + version + "/";
        return archives(version).stream().map(name -> Map.of("name", name,
                "download", "https://www.apache.org/dyn/closer.lua/johnzon/" + directory + name,
                "url", DOWNLOADS + directory + name)).toList();
    }

    static void verifyFiles(final String version, final String files) throws IOException {
        for (final String name : archives(version)) {
            for (final String suffix : List.of("", ".asc", ".sha512")) {
                if (!files.contains("href=\"" + name + suffix + "\"")) {
                    throw new IOException("Missing Apache download: " + name + suffix);
                }
            }
        }
    }

    static String latest(final String index, final int major) {
        return Pattern.compile("href=\"johnzon-(" + major + "\\.(\\d+)\\.(\\d+))/\"").matcher(index).results()
                .max(Comparator.comparingInt((MatchResult match) -> Integer.parseInt(match.group(2)))
                        .thenComparingInt(match -> Integer.parseInt(match.group(3))))
                .orElseThrow(() -> new IllegalStateException("No published Johnzon " + major + ".x release")).group(1);
    }

    private static String listing(final String path) throws IOException {
        final URLConnection connection = URI.create(DOWNLOADS + path).toURL().openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(30000);
        try (InputStream input = connection.getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}

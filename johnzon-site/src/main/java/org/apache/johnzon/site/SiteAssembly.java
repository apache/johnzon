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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Assemble a preview or an ASF website from a completed site build and release Javadoc. */
public final class SiteAssembly {
    private SiteAssembly() {
        // Command line entry point
    }

    public static void main(final String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Expected the release target directory and optional SVN snapshot");
        }
        assemble(Path.of("."), Path.of(args[0]), args.length == 2 ? Path.of(args[1]) : null);
    }

    static void assemble(final Path repository, final Path releaseTarget, final Path history) throws IOException {
        final Path target = repository.resolve("johnzon-site/target");
        final Map<String, String> versions = Releases.read(target.resolve("releases.properties"));
        final Path site = target.resolve("site");
        final Path docs = javadoc(releaseTarget, versions.get("release"));
        require(site.resolve("index.html"), "Download " + versions.get("release"));
        for (final String version : versions.values()) {
            require(site.resolve("download/index.html"), "johnzon-" + version + "-source-release.zip");
        }
        require(site.resolve("search.json"), "/docs/");

        final Path website = target.resolve("website");
        final Path output = history == null ? website : website.resolve("output");
        Files.createDirectory(website);
        if (history != null) {
            Files.copy(repository.resolve(".asf.yaml"), website.resolve(".asf.yaml"));
            copy(history, output);
            Files.copy(repository.resolve("johnzon-site/src/main/site/.htaccess"), output.resolve(".htaccess"),
                    StandardCopyOption.REPLACE_EXISTING);
            require(output.resolve("changelog.html"), "<html");
            require(output.resolve("archives/0.7-incubating/index.html"), "<html");
        }
        copy(site, output);
        copy(docs, output.resolve("apidocs"));
    }

    static Path javadoc(final Path target, final String version) throws IOException {
        for (final String directory : List.of("site/apidocs", "reports/apidocs")) {
            final Path docs = target.resolve(directory);
            final Path index = docs.resolve("index.html");
            if (Files.isRegularFile(index)) {
                require(index, "Johnzon " + version + " API");
                return docs;
            }
        }
        throw new IOException("Missing aggregate Javadoc in " + target);
    }

    private static void require(final Path file, final String text) throws IOException {
        if (!Files.readString(file).contains(text)) {
            throw new IOException("Expected " + text + " in " + file);
        }
    }

    private static void copy(final Path root, final Path output) throws IOException {
        // Never mix the archived API documentation with the new aggregate.
        final Path oldDocs = root.resolve("apidocs");
        try (Stream<Path> paths = Files.walk(root)) {
            for (final Path path : paths.filter(p -> !p.startsWith(oldDocs) && Files.isRegularFile(p)).collect(Collectors.toList())) {
                final Path target = output.resolve(root.relativize(path));
                Files.createDirectories(target.getParent());
                Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}

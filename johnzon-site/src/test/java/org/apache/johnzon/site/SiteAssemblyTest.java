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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SiteAssemblyTest {
    @TempDir
    private Path root;

    @Test
    void acceptsBothAggregateLayoutsAndRejectsMismatchedVersions() throws IOException {
        assertThrows(IOException.class, () -> SiteAssembly.javadoc(root, "2.10.0"));
        for (final String dir : new String[]{"site/apidocs", "reports/apidocs"}) {
            final Path docs = root.resolve(dir);
            write(dir + "/index.html", "Apache Johnzon 2.10.0 API");
            assertEquals(docs, SiteAssembly.javadoc(root, "2.10.0"));
            assertThrows(IOException.class, () -> SiteAssembly.javadoc(root, "2.1.0"));
            Files.delete(docs.resolve("index.html"));
        }
    }

    @Test
    void overlaysGeneratedPagesAndReplacesArchivedJavadoc() throws IOException {
        write("johnzon-site/target/releases.properties", "release=2.10.0\nlegacy=1.3.2\n");
        write("johnzon-site/target/site/index.html", "Download 2.10.0");
        write("johnzon-site/target/site/download/index.html", "johnzon-2.10.0-source-release.zip johnzon-1.3.2-source-release.zip");
        write("johnzon-site/target/site/search.json", "[{\"url\":\"/docs/\"}]");
        write("release/site/apidocs/index.html", "Apache Johnzon 2.10.0 API");
        write(".asf.yaml", "staging: {}");
        write("johnzon-site/src/main/site/.htaccess", "# site configuration");
        write("history/.htaccess", "# archived configuration");
        write("history/index.html", "old page");
        write("history/archives/0.7-incubating/index.html", "<html>archive");
        write("history/changelog.html", "<html>report");
        write("history/apidocs/old.html", "old docs");

        SiteAssembly.assemble(root, root.resolve("release"), root.resolve("history"));
        final Path website = root.resolve("johnzon-site/target/website");
        assertEquals("staging: {}", Files.readString(website.resolve(".asf.yaml")));
        assertEquals("# site configuration", Files.readString(website.resolve("output/.htaccess")));
        assertEquals("Download 2.10.0", Files.readString(website.resolve("output/index.html")));
        assertEquals("<html>report", Files.readString(website.resolve("output/changelog.html")));
        assertEquals("Apache Johnzon 2.10.0 API", Files.readString(website.resolve("output/apidocs/index.html")));
        assertFalse(Files.exists(website.resolve("output/apidocs/old.html")));
    }

    private void write(final String name, final String text) throws IOException {
        final Path file = root.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }
}

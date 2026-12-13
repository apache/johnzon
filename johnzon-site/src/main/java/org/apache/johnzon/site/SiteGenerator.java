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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;

import io.yupiik.asciidoc.parser.Parser;
import io.yupiik.asciidoc.renderer.html.AsciidoctorLikeHtmlRenderer;

public final class SiteGenerator {
    static final String SITE_URL = "https://johnzon.apache.org/";
    private static final Map<String, String> REDIRECTS = Map.of(
            "download.html", "download/",
            "security.html", "security/",
            "vulnerabilities.html", "vulnerabilities/",
            "privacy-policy.html", "privacy-policy/",
            "mail-lists.html", "community/#mailing-lists",
            "mailing-lists.html", "community/#mailing-lists",
            "scm.html", "community/#source-code");

    private SiteGenerator() {
        // Maven entry point
    }

    public static void main(final String[] args) throws Exception {
        final Path output = Path.of(args[1]);
        final Map<String, String> config = new LinkedHashMap<>(Releases.detect(output.getParent()));
        config.put("jsonp", args[4]);
        config.put("jsonb", args[5]);
        generate(Path.of(args[0]), output, args[2], args[3], config);
    }

    static void generate(final Path source, final Path output, final String basePath, final String api,
                         final Map<String, String> config) throws Exception {
        final String root = basePath.replaceFirst("/+$", "");
        if (!root.isEmpty() && !root.matches("(/[A-Za-z0-9_-][A-Za-z0-9._-]*)+")) {
            throw new IllegalArgumentException("Expected a site path such as /preview/");
        }
        final String javadoc = api.startsWith("/") ? root + api : api;
        final Path content = source.resolve("content");
        final Map<String, Map<String, Object>> pages = new LinkedHashMap<>();
        final JsonArrayBuilder index = Json.createArrayBuilder();
        final Map<String, String> attributes = Map.of("root", root, "javadoc", javadoc,
                "release", config.get("release"), "jsonp-version", config.get("jsonp"), "jsonb-version", config.get("jsonb"),
                "idprefix", "", "idseparator", "-", "noheader", "true");
        final Parser parser = new Parser(new Parser.Configuration().setGlobalAttributes(attributes));
        final Parser.ParserContext context = new Parser.ParserContext((ref, encoding) -> Optional.empty());
        final var rendering = new AsciidoctorLikeHtmlRenderer.Configuration().setAttributes(attributes)
                .setSectionTag("section").setSectionIdOnTitle(true).setSkipSectionBody(true);
        try (Stream<Path> paths = Files.walk(content)) {
            for (final Path path : paths.filter(p -> p.toString().endsWith(".adoc")).sorted().toList()) {
                final String uri = content.relativize(path).toString().replace('\\', '/').replaceFirst("\\.adoc$", "/");
                final var doc = parser.parse(Files.readString(path), context);
                final var renderer = new AsciidoctorLikeHtmlRenderer(rendering);
                renderer.visit(doc);
                final var outline = new SiteIndex(doc.header().title(), root + "/" + uri, index, renderer.context());
                outline.visitBody(doc.body());
                // The renderer adds a newline after inline links, even before punctuation.
                final String body = renderer.result().replace("</a>\n", "</a>");
                pages.put(uri, Map.of("uri", uri, "title", doc.header().title(),
                        "description", doc.header().attributes().getOrDefault("description", ""),
                        "body", body, "sections", outline.result()));
            }
        }

        final SiteTemplates templates = new SiteTemplates(source.resolve("templates"), pages, config, root, javadoc);
        copyAssets(source.resolve("assets"), output);
        if (root.isEmpty()) {
            Files.writeString(output.resolve("sitemap.xml"), templates.render("sitemap", Map.of("pages", pages.values(), "siteUrl", SITE_URL)));
            Files.writeString(output.resolve("robots.txt"), "Sitemap: " + SITE_URL + "sitemap.xml\n");
        }
        for (final Map.Entry<String, String> alias : REDIRECTS.entrySet()) {
            final String destination = alias.getValue();
            Files.writeString(output.resolve(alias.getKey()), templates.render("redirect",
                    Map.of("destination", destination, "root", root, "keepHash", !destination.contains("#"))));
        }
        Files.writeString(output.resolve("index.html"), templates.page(""));
        Files.writeString(output.resolve("404.html"), templates.page("404.html"));
        for (final String uri : pages.keySet()) {
            final Path directory = Files.createDirectories(output.resolve(uri));
            Files.writeString(directory.resolve("index.html"), templates.page(uri));
        }
        Files.writeString(output.resolve("search.json"), index.build().toString());
    }

    private static void copyAssets(final Path assets, final Path output) throws IOException {
        try (Stream<Path> paths = Files.walk(assets)) {
            for (final Path path : paths.filter(Files::isRegularFile).toList()) {
                final Path target = output.resolve(assets.relativize(path));
                Files.createDirectories(target.getParent());
                Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}

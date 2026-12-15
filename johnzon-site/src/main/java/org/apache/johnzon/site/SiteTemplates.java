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
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import io.yupiik.fusion.framework.handlebars.HandlebarsCompiler;
import io.yupiik.fusion.framework.handlebars.spi.Template;

final class SiteTemplates {
    private static final List<String> GUIDES = List.of("guide", "core", "mapper", "jsonb", "jaxrs", "websocket", "extras");
    private static final String DESCRIPTION = "Use Apache Johnzon for JSON Processing (JSON-P) and JSON Binding (JSON-B) in Java. "
            + "Find Maven dependencies, code examples and API documentation.";

    private final Map<String, Template> templates = new HashMap<>();
    private final Map<String, Map<String, Object>> pages;
    private final Map<String, Object> common;
    private final String current;
    private final String legacy;
    private final boolean preview;

    SiteTemplates(final Path directory, final Map<String, Map<String, Object>> pages,
                  final Map<String, String> config, final String root, final String javadoc) throws Exception {
        this.pages = pages;
        this.current = config.get("release");
        this.legacy = config.get("legacy");
        this.preview = !root.isEmpty();
        this.common = Map.of("pages", pages.values(), "root", root, "siteUrl", SiteGenerator.SITE_URL,
                "javadoc", javadoc, "year", Year.now().getValue(), "release", current, "bindings", BindingExamples.render(),
                "installations", List.of(Installation.example("jsonb", config), Installation.example("core", config)));
        compile(directory);
    }

    private void compile(final Path directory) throws IOException {
        final Map<String, String> sources = new HashMap<>();
        try (Stream<Path> files = Files.list(directory)) {
            for (final Path file : files.filter(p -> p.toString().endsWith(".hbs")).toList()) {
                final String name = file.getFileName().toString();
                sources.put(name.substring(0, name.length() - 4), Files.readString(file).stripTrailing());
            }
        }
        final HandlebarsCompiler compiler = new HandlebarsCompiler();
        final var settings = new HandlebarsCompiler.Settings().partials(sources).cachePartials(true);
        sources.forEach((name, source) -> templates.put(name, compiler.compile(new HandlebarsCompiler.CompilationContext(settings, source))));
    }

    String render(final String name, final Map<String, ?> model) {
        return Objects.requireNonNull(templates.get(name), "Missing template: " + name + ".hbs").render(model);
    }

    String page(final String uri) {
        final Map<String, Object> model = new HashMap<>(common);
        final boolean home = uri.isEmpty();
        final boolean error = uri.equals("404.html");
        model.put("home", home);
        model.put("uri", uri);
        model.put("docs", uri.startsWith("docs/"));
        model.put("noindex", error || preview);
        model.put("description", DESCRIPTION);
        final List<Map<String, String>> navigation = List.of(link(uri, "docs/", "Documentation"),
                link(uri, "download/", "Download"), link(uri, "community/", "Community"), link(uri, "security/", "Security"));
        model.put("navigation", navigation);
        model.put("projectLinks", navigation.subList(1, navigation.size()));
        addGuides(model, uri);

        if (home) {
            model.put("title", "Apache Johnzon — JSON-P and JSON-B for Java");
            model.put("main", render("index", model));
        } else if (error) {
            model.put("title", "Page not found — Apache Johnzon");
            model.put("main", render("error404", model));
        } else {
            final Map<String, Object> page = pages.get(uri);
            model.put("heading", page.get("title"));
            model.put("title", page.get("title") + " — Apache Johnzon");
            model.put("description", page.get("description"));
            model.put("sections", page.get("sections"));
            String body = (String) page.get("body");
            if ("docs/".equals(uri)) {
                body = body.replace("<!-- setup -->", render("setup", model))
                        .replace("<!-- versions -->", render("versions", model));
            } else if ("download/".equals(uri)) {
                body = body.replace("<!-- current -->", release(current))
                        .replace("<!-- legacy -->", release(legacy));
            }
            model.put("body", body);
            model.put("main", render("page", model));
        }
        return render("layout", model);
    }

    private String release(final String version) {
        return render("release", Map.of("version", version, "files", Releases.downloads(version)));
    }

    private static Map<String, String> link(final String uri, final String path, final String title) {
        return Map.of("uri", path, "title", title, "current", uri.equals(path) ? "page" : uri.startsWith(path) ? "true" : "");
    }

    private void addGuides(final Map<String, Object> model, final String uri) {
        final List<Map<String, Object>> guides = new ArrayList<>();
        int nextIndex = -1;
        for (final String id : GUIDES) {
            final String path = "guide".equals(id) ? "docs/" : "docs/" + id + "/";
            final Map<String, Object> page = Objects.requireNonNull(pages.get(path), "Missing guide: " + path);
            final String artifact = "guide".equals(id) || "extras".equals(id) ? "" : "johnzon-" + id;
            final boolean active = uri.equals(path);
            guides.add(Map.of("id", id, "uri", path, "current", active, "artifact", artifact,
                    "title", page.get("title"), "description", page.get("description")));
            if (active && !artifact.isEmpty()) {
                model.put("artifact", artifact);
                model.put("maven", Installation.dependency("org.apache.johnzon", artifact, current));
                nextIndex = guides.size();
            }
        }
        model.put("guides", guides);
        model.put("modules", guides.subList(1, guides.size()));
        if (nextIndex >= 0 && nextIndex < guides.size()) {
            model.put("next", guides.get(nextIndex));
        }
    }
}

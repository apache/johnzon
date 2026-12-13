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
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import io.yupiik.asciidoc.parser.Parser;
import io.yupiik.asciidoc.renderer.html.AsciidoctorLikeHtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

public final class SiteGenerator {
    private static final String SITE_URL = "https://johnzon.apache.org/";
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
        final Configuration engine = new Configuration(Configuration.VERSION_2_3_34);
        engine.setDirectoryForTemplateLoading(source.resolve("templates").toFile());
        engine.setDefaultEncoding("UTF-8");
        engine.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        final Template layout = engine.getTemplate("layout.ftl");

        final Path content = source.resolve("content");
        final Map<String, Map<String, Object>> pages = new LinkedHashMap<>();
        final JsonArrayBuilder index = Json.createArrayBuilder();
        final Map<String, String> attributes = Map.of("root", root, "javadoc", javadoc,
                "idprefix", "", "idseparator", "-", "noheader", "true");
        final Parser parser = new Parser(new Parser.Configuration().setGlobalAttributes(attributes));
        final Parser.ParserContext context = new Parser.ParserContext((ref, encoding) -> Optional.empty());
        final var rendering = new AsciidoctorLikeHtmlRenderer.Configuration().setAttributes(attributes)
                .setSectionTag("section").setSectionIdOnTitle(true).setSkipSectionBody(true);
        try (Stream<Path> paths = Files.walk(content)) {
            for (final Path path : paths.filter(p -> p.toString().endsWith(".adoc")).sorted().toList()) {
                final String uri = content.relativize(path).toString().replace('\\', '/').replaceFirst("\\.adoc$", "/");
                final String text = Files.readString(path)
                        .replace("{release}", config.get("release"))
                        .replace("{jsonp-version}", config.get("jsonp"))
                        .replace("{jsonb-version}", config.get("jsonb"));
                final var doc = parser.parse(text, context);
                final var renderer = new AsciidoctorLikeHtmlRenderer(rendering);
                renderer.visit(doc);
                // The renderer adds a newline after inline links, even before punctuation.
                final String body = renderer.result().replace("</a>\n", "</a>");
                final String title = doc.header().title();
                pages.put(uri, Map.of("uri", uri, "title", title,
                        "description", doc.header().attributes().getOrDefault("description", ""),
                        "body", body, "sections", sections(body, title, root + "/" + uri, index)));
            }
        }

        final Map<String, Object> model = new LinkedHashMap<>();
        model.put("pagesByUri", pages);
        model.put("root", root);
        model.put("siteUrl", SITE_URL);
        model.put("javadoc", javadoc);
        model.put("examples", BindingExamples.render());
        model.put("config", config);
        copyAssets(source.resolve("assets"), output);
        if (root.isEmpty()) {
            try (Writer out = Files.newBufferedWriter(output.resolve("sitemap.xml"))) {
                engine.getTemplate("sitemap.ftl").process(model, out);
            }
            Files.writeString(output.resolve("robots.txt"), "Sitemap: " + SITE_URL + "sitemap.xml\n");
        }
        final Template redirect = engine.getTemplate("redirect.ftl");
        for (final Map.Entry<String, String> alias : REDIRECTS.entrySet()) {
            try (Writer out = Files.newBufferedWriter(output.resolve(alias.getKey()))) {
                redirect.process(Map.of("destination", alias.getValue(), "root", root), out);
            }
        }
        render(layout, model, "index.ftl", output.resolve("index.html"));
        render(layout, model, "error404.ftl", output.resolve("404.html"));
        for (final Map.Entry<String, Map<String, Object>> page : pages.entrySet()) {
            model.put("content", page.getValue());
            render(layout, model, "page.ftl", output.resolve(page.getKey()).resolve("index.html"));
        }
        Files.writeString(output.resolve("search.json"), index.build().toString());
    }

    // Build navigation and search from the headings and text readers actually see.
    private static List<Map<String, Object>> sections(final String body, final String page, final String url, final JsonArrayBuilder index) {
        final List<Map<String, Object>> toc = new ArrayList<>();
        final StringBuilder text = new StringBuilder();
        String anchor = "";
        String title = page;
        final Element content = Jsoup.parseBodyFragment(body).body();
        content.select("section").unwrap();
        for (final Element block : content.children()) {
            if (block.tagName().matches("h[2-6]")) {
                addEntry(index, title, url + anchor, text);
                text.setLength(0);
                anchor = "#" + block.id();
                title = page + " · " + block.text();
                final int level = Integer.parseInt(block.tagName().substring(1)) - 1;
                toc.add(Map.of("id", block.id(), "level", level, "title", block.html()));
            } else {
                text.append(block.text()).append(' ');
            }
        }
        addEntry(index, title, url + anchor, text);
        return toc;
    }

    private static void addEntry(final JsonArrayBuilder index, final String title, final String url, final StringBuilder text) {
        index.add(Json.createObjectBuilder().add("title", title)
                .add("text", text.toString().replaceAll("\\s+", " ").trim()).add("url", url));
    }

    private static void render(final Template layout, final Map<String, Object> model, final String template, final Path file)
            throws IOException, TemplateException {
        model.put("template", template);
        Files.createDirectories(file.getParent());
        try (Writer out = Files.newBufferedWriter(file)) {
            layout.process(model, out);
        }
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

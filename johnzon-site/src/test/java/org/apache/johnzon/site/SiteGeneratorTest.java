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
import java.io.StringReader;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SiteGeneratorTest {
    private static final String BASE = "https://example.org/preview/";
    private static final Map<String, String> CONFIG = Map.of(
            "release", "2.10.0", "legacy", "1.3.2", "jsonp", "2.1.3", "jsonb", "3.0.1");
    private static final Path WEBSITE = Path.of("target/site");
    private final Map<Path, Document> pages = new HashMap<>();
    private Path output;

    @BeforeAll
    void render(@TempDir final Path directory) throws Exception {
        output = directory;
        SiteGenerator.generate(Path.of("src/main/site"), output, "/preview/", "https://example.org/api/", CONFIG);
        try (Stream<Path> files = Files.walk(output)) {
            for (final Path path : files.filter(p -> p.toString().endsWith(".html")).collect(Collectors.toList())) {
                pages.put(path, Jsoup.parse(Files.readString(path), BASE + output.relativize(path).toString().replace('\\', '/')));
            }
        }
    }

    @Test
    void linksAndSearchEntriesResolveUnderTheSitePrefix() throws IOException {
        for (final Document page : pages.values()) {
            final Set<String> ids = new HashSet<>();
            for (final Element element : page.select("[id]")) {
                assertTrue(ids.add(element.id()), page.baseUri() + " has duplicate id " + element.id());
            }
            for (final Element element : page.select("[href], [src], [data-index]")) {
                final String attribute = element.hasAttr("href") ? "href" : element.hasAttr("src") ? "src" : "data-index";
                checkLink(element.absUrl(attribute), page.baseUri());
            }
        }
        try (JsonReader reader = Json.createReader(Files.newBufferedReader(output.resolve("public/search.json")))) {
            final Set<String> urls = new HashSet<>();
            for (final JsonObject entry : reader.readArray().getValuesAs(JsonObject.class)) {
                final String url = entry.getString("url");
                assertTrue(urls.add(url), "Duplicate search result " + url);
                checkLink(URI.create(BASE).resolve(url).toString(), "search.json");
            }
            assertTrue(urls.contains("/preview/docs/mapper/#johnzonconverter"));
        }
    }

    @Test
    void preservesInlineCodeAndListingLanguages() {
        final Document core = pages.get(output.resolve("docs/core/index.html"));
        assertEquals("/-", core.selectFirst(".section-links a[href='#json-pointer-and--'] code").text());
        assertTrue(core.select(".listingblock pre code[data-lang=java]").text().contains("JsonGenerator.PRETTY_PRINTING"));
        final Document jaxrs = pages.get(output.resolve("docs/jaxrs/index.html"));
        assertTrue(jaxrs.select("article code").eachText().contains("*/*+json"));
    }

    @Test
    void resolvesVersionAttributesInDependencyListings() {
        final Document extras = pages.get(output.resolve("docs/extras/index.html"));
        final String dependencies = extras.select("article code[data-lang=xml]").text();
        assertTrue(dependencies.contains("<version>" + CONFIG.get("release") + "</version>"));
        assertFalse(dependencies.contains("{release}"));

        final Document download = pages.get(output.resolve("download/index.html"));
        final String apis = download.select("article code[data-lang=xml]").text();
        assertTrue(apis.contains("<version>" + CONFIG.get("jsonp") + "</version>"));
        assertTrue(apis.contains("<version>" + CONFIG.get("jsonb") + "</version>"));
    }

    @Test
    void indexesCodeAndTablesUnderTheNearestHeading() throws IOException {
        final Map<String, String> text = new HashMap<>();
        try (JsonReader reader = Json.createReader(Files.newBufferedReader(output.resolve("public/search.json")))) {
            for (final JsonObject entry : reader.readArray().getValuesAs(JsonObject.class)) {
                text.put(entry.getString("url"), entry.getString("text"));
            }
        }
        final String core = "/preview/docs/core/#";
        final String generator = text.get(core + "jsongeneratorfactory");
        assertTrue(generator.contains("Json.createGeneratorFactory"));
        assertTrue(generator.contains("org.apache.johnzon.buffer-strategy"));
        assertFalse(text.get(core + "factory-configuration").contains("Json.createGeneratorFactory"));
        assertTrue(text.get("/preview/security/#reporting-a-vulnerability").contains("security@apache.org."));
        final String legacy = text.get("/preview/download/#johnzon-13x");
        assertTrue(legacy.contains("Java EE 8 API dependencies"));
        assertTrue(legacy.contains("geronimo-jsonb_1.0_spec"));
        assertTrue(text.get("/preview/download/#maven-dependencies").contains("<version>" + CONFIG.get("jsonb") + "</version>"));
    }

    private void checkLink(final String link, final String source) {
        assertFalse(link.isEmpty(), "Invalid URL in " + source);
        final URI uri = URI.create(link);
        if (!"example.org".equals(uri.getHost()) || link.equals("https://example.org/api/")) {
            return;
        }
        final String message = source + " links to " + link;
        // Vite resolves source assets from the project root and applies the site prefix later.
        final String asset = uri.getPath().substring(1);
        if (asset.equals("site.js") || asset.equals("main.css")) {
            assertTrue(Files.isRegularFile(Path.of("src/main/site/frontend", asset)), message);
            return;
        }
        if (asset.startsWith("img/") || asset.equals("favicon.ico")) {
            assertTrue(Files.isRegularFile(Path.of("src/main/site/assets", asset)), message);
            return;
        }
        assertTrue(link.startsWith(BASE), message);
        final String path = uri.getPath().substring(URI.create(BASE).getPath().length());
        final Path root = path.equals("search.json") ? output.resolve("public") : output;
        final Path file = root.resolve(path.endsWith("/") || path.isEmpty() ? path + "index.html" : path);
        assertTrue(Files.isRegularFile(file), message);
        if (uri.getFragment() != null) {
            assertNotNull(pages.get(file).getElementById(uri.getFragment()), message);
        }
    }

    @Test
    void onlyCanonicalPagesAppearInTheSitemap(@TempDir final Path production) throws Exception {
        SiteGenerator.generate(Path.of("src/main/site"), production, "/", "/apidocs/index.html", CONFIG);
        final String origin = "https://johnzon.apache.org/";
        assertEquals("Sitemap: " + origin + "sitemap.xml", Files.readString(production.resolve("public/robots.txt")).trim());
        assertFalse(Files.exists(output.resolve("public/sitemap.xml")));
        assertFalse(Files.exists(output.resolve("public/robots.txt")));
        final Set<String> canonical = new HashSet<>();
        final Set<String> titles = new HashSet<>();
        final Set<String> descriptions = new HashSet<>();
        for (final Map.Entry<Path, Document> entry : pages.entrySet()) {
            final Path path = output.relativize(entry.getKey());
            assertNotNull(entry.getValue().selectFirst("meta[name=robots][content=noindex]"), path.toString());
            final Document page = Jsoup.parse(Files.readString(production.resolve(path)));
            if (!path.endsWith("index.html")) {
                assertTrue(page.select("link[rel=canonical]").isEmpty());
                continue;
            }
            final String url = origin + path.toString().replace('\\', '/').replace("index.html", "");
            assertEquals(List.of(url), page.select("link[rel=canonical]").eachAttr("href"));
            assertTrue(page.select("meta[name=robots]").isEmpty());
            assertTrue(canonical.add(url));
            assertTrue(!page.title().isBlank() && titles.add(page.title()), url);
            final String description = page.selectFirst("meta[name=description]").attr("content");
            assertTrue(!description.isBlank() && descriptions.add(description), url);
        }
        final Document sitemap = Jsoup.parse(Files.readString(production.resolve("public/sitemap.xml")), "", Parser.xmlParser());
        final List<String> urls = sitemap.select("urlset > url > loc").eachText();
        assertEquals(canonical, new HashSet<>(urls));
        assertEquals(canonical.size(), urls.size());
    }

    @Test
    void guidesExposeNavigationAndSectionLinksWithoutToggles() {
        for (final Document page : pages.values()) {
            if (!page.baseUri().startsWith(BASE + "docs/")) {
                continue;
            }
            assertEquals(4, page.select(".nav-links a").size());
            for (final Element button : page.select("button[aria-controls]")) {
                assertNotNull(page.getElementById(button.attr("aria-controls")));
            }
            assertEquals(8, page.select(".docs-nav a").size());
            assertEquals(page.select(".docs-nav a").eachAttr("href"), page.select(".menu-guides a").eachAttr("href"));
            assertEquals(page.select(".section-links a").eachAttr("href"), page.select(".menu-outline a").eachAttr("href"));
            assertEquals(page.baseUri(), page.selectFirst(".docs-nav a[aria-current=page]").absUrl("href") + "index.html");
            assertTrue(page.select(".docs-nav button, .nav-links button, details .section-links, .section-links details").isEmpty());
            final List<String> headings = page.select("article :is(h2,h3,h4)[id]").eachAttr("id");
            assertFalse(headings.isEmpty());
            assertEquals(headings, page.select(".section-links a").stream()
                    .map(link -> link.attr("href").substring(1)).collect(Collectors.toList()));
        }
    }

    @Test
    void viteBundlesTheRenderedPagesAndTheirAssets() throws IOException {
        assumeTrue(Files.isDirectory(WEBSITE), "Requires the website profile");
        final Document home = Jsoup.parse(Files.readString(WEBSITE.resolve("index.html")));
        final String base = home.selectFirst("a.brand").attr("href");
        final String script = home.selectFirst("script[type=module][src]").attr("src");
        final String stylesheet = home.selectFirst("link[rel=stylesheet]").attr("href");
        assertTrue(script.matches(base + "assets/site-[\\w-]+\\.js"), script);
        assertTrue(stylesheet.matches(base + "assets/main-[\\w-]+\\.css"), stylesheet);

        for (final Path path : pages.keySet()) {
            final Document page = Jsoup.parse(Files.readString(WEBSITE.resolve(output.relativize(path))));
            if (page.selectFirst("meta[http-equiv=refresh]") != null) {
                continue;
            }
            assertEquals(List.of(script), page.select("script[src]").eachAttr("src"), path.toString());
            assertEquals(List.of(stylesheet), page.select("link[rel=stylesheet]").eachAttr("href"), path.toString());
            assertFalse(page.selectFirst("a.brand").attr("aria-label").isBlank(), path.toString());
            assertTrue(page.select(".site-nav img").isEmpty(), path.toString());
            for (final Element image : page.select("img[src], link[rel~=icon]")) {
                final String url = image.hasAttr("src") ? image.attr("src") : image.attr("href");
                assertTrue(url.startsWith(base) && Files.isRegularFile(WEBSITE.resolve(url.substring(base.length()))), url);
            }
        }

        final Path css = WEBSITE.resolve(stylesheet.substring(base.length()));
        final Set<Path> expected = new HashSet<>(List.of(css, WEBSITE.resolve(script.substring(base.length()))));
        final Set<String> icons = new HashSet<>();
        final var urls = Pattern.compile("url\\(([\"']?)(.*?)\\1\\)").matcher(Files.readString(css));
        while (urls.find()) {
            final String url = urls.group(2);
            if (url.startsWith("data:image/svg+xml")) {
                icons.add(url);
                continue;
            }
            assertTrue(url.matches(base + "assets/.+-[\\w-]+\\.woff2"), url);
            expected.add(WEBSITE.resolve(url.substring(base.length())));
        }
        assertTrue(Files.isRegularFile(WEBSITE.resolve("search.json")));
        assertEquals(5, expected.stream().filter(p -> p.toString().endsWith(".woff2")).count());
        assertEquals(2, icons.size(), "Inline ASF and GitHub logos");
        try (Stream<Path> files = Files.list(WEBSITE.resolve("assets"))) {
            assertEquals(expected, files.collect(Collectors.toSet()));
        }
    }

    @Test
    void rendersCodeAndListingControlsBeforeTheBrowserRunsScripts() throws IOException {
        assumeTrue(Files.isDirectory(WEBSITE), "Requires the website profile");
        for (final Path path : pages.keySet()) {
            final Path relative = output.relativize(path);
            final Document source = Jsoup.parse(Files.readString(Path.of("target/frontend").resolve(relative)));
            final Document page = Jsoup.parse(Files.readString(WEBSITE.resolve(relative)));
            assertEquals(codeSamples(source), codeSamples(page), relative.toString());
            assertEquals(source.select(".listingblock pre code").size(),
                    page.select(".listingblock > .code-head .copy-btn").size(), relative.toString());
            for (final Element code : page.select(".panes pre code, .examples pre code")) {
                assertEquals(code.wholeText().lines().count(), code.select("> .line").size(), relative.toString());
            }
            for (final Element code : page.select("pre code:is(.language-java, .language-json, .language-xml, .language-kotlin)")) {
                assertNotNull(code.selectFirst(".token"), relative.toString());
            }
        }
    }

    private List<String> codeSamples(final Document page) {
        return page.select("pre code").stream().map(code -> code.wholeText().stripTrailing()).toList();
    }

    @Test
    void includesLicensesForTheBundledDependencies() throws IOException {
        assumeTrue(Files.isDirectory(WEBSITE), "Requires the website profile");
        final Map<String, String> licenses = Map.of(
                "@fontsource/open-sans", "SIL Open Font License",
                "@fontsource-variable/dm-sans", "SIL Open Font License",
                "@primer/octicons", "MIT License",
                "prismjs", "MIT LICENSE");
        for (final var entry : licenses.entrySet()) {
            final Path license = WEBSITE.resolve("vendor").resolve(entry.getKey()).resolve("LICENSE");
            assertTrue(Files.readString(license).contains(entry.getValue()), license.toString());
        }
    }

    @Test
    void installationExamplesMatchTheCopyButtonsAndGuides() {
        final Document home = pages.get(output.resolve("index.html"));
        final Document setup = pages.get(output.resolve("docs/index.html"));
        assertEquals(6, home.select(".examples pre code").size());
        assertEquals(home.select(".examples").html(), setup.select(".examples").html());
        for (final String api : List.of("jsonb", "core")) {
            final Document guide = pages.get(output.resolve("docs/" + api + "/index.html"));
            final String snippet = guide.selectFirst(".artifact-line button").attr("data-copy");
            assertTrue(snippet.contains("<artifactId>johnzon-" + api + "</artifactId>"));
            assertTrue(snippet.contains("<version>2.10.0</version>"));
            final Element maven = home.selectFirst("[data-api=" + api + "] .language-xml");
            assertTrue(maven.children().isEmpty());
            assertTrue(maven.wholeText().startsWith(snippet));
            final String gradle = home.selectFirst("[data-api=" + api + "] .language-kotlin").wholeText();
            assertTrue(gradle.contains("org.apache.johnzon:johnzon-" + api + ":2.10.0"));
            assertTrue(gradle.contains("jakarta.json:jakarta.json-api:2.1.3"));
            assertEquals("jsonb".equals(api), gradle.contains("jakarta.json.bind:jakarta.json.bind-api:3.0.1"));
        }
    }

    @Test
    void bothReleasesLinkToArchivesAndVerificationFiles() {
        final Document page = pages.get(output.resolve("download/index.html"));
        final List<String> links = page.select("article a").eachAttr("href");
        for (final String version : List.of("2.10.0", "1.3.2")) {
            for (final String file : List.of("apache-johnzon-" + version + "-bin.zip", "johnzon-" + version + "-source-release.zip")) {
                final String path = "johnzon/johnzon-" + version + "/" + file;
                assertTrue(links.contains("https://www.apache.org/dyn/closer.lua/" + path));
                assertTrue(links.contains("https://downloads.apache.org/" + path + ".sha512"));
                assertTrue(links.contains("https://downloads.apache.org/" + path + ".asc"));
            }
        }
    }

    @Test
    void examplesMatchTheSelectedJsonbOptions() {
        final Document home = pages.get(output.resolve("index.html"));
        assertTrue(home.selectFirst("a.release").text().contains("2.10.0"));
        for (final boolean snake : new boolean[]{true, false}) {
            for (final boolean nulls : new boolean[]{false, true}) {
                final String selector = "[data-options=" + snake + "-" + nulls + "] code";
                final String json = home.selectFirst(".output " + selector).wholeText();
                try (JsonReader reader = Json.createReader(new StringReader(json))) {
                    final JsonObject book = reader.readObject();
                    assertEquals(1965, book.getInt(snake ? "release_year" : "releaseYear"));
                    assertEquals(nulls, book.containsKey("subtitle"));
                }
                final String java = home.selectFirst(".full-source " + selector).wholeText();
                assertTrue(java.contains("withNullValues(" + nulls + ")"));
                assertTrue(java.contains(snake ? "LOWER_CASE_WITH_UNDERSCORES" : "IDENTITY"));
            }
        }
    }
}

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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;

import io.yupiik.asciidoc.model.Body;
import io.yupiik.asciidoc.model.ConditionalBlock;
import io.yupiik.asciidoc.model.Element;
import io.yupiik.asciidoc.model.OpenBlock;
import io.yupiik.asciidoc.model.Paragraph;
import io.yupiik.asciidoc.model.Section;
import io.yupiik.asciidoc.renderer.Visitor;
import io.yupiik.asciidoc.renderer.VisitorSibling;
import io.yupiik.asciidoc.renderer.html.AsciidoctorLikeHtmlRenderer;

final class SiteIndex implements Visitor<List<Map<String, Object>>> {
    private final VisitorSibling sibling = new VisitorSibling();
    private final List<Map<String, Object>> sections = new ArrayList<>();
    private final StringBuilder text = new StringBuilder();
    private final String page;
    private final String url;
    private final JsonArrayBuilder index;
    private final ConditionalBlock.Context context;
    private Map<Element, String> ids;
    private String title;
    private String anchor = "";

    SiteIndex(final String page, final String url, final JsonArrayBuilder index, final ConditionalBlock.Context context) {
        this.page = page;
        this.url = url;
        this.index = index;
        this.context = context;
        this.title = page;
    }

    @Override
    public ConditionalBlock.Context context() {
        return context;
    }

    @Override
    public void visitBody(final Body body) {
        ids = sibling.sectionIds(body, context);
        Visitor.super.visitBody(body);
        addEntry();
    }

    @Override
    public void visitSection(final Section section) {
        addEntry();
        final String id = ids.get(section.title());
        anchor = "#" + id;
        title = page + " · " + sibling.titleText(section.title(), context);
        // Preserve inline markup in navigation while search uses the plain title.
        final var heading = new AsciidoctorLikeHtmlRenderer();
        heading.visitElement(new Paragraph(List.of(section.title()), Map.of("nowrap", "true")));
        sections.add(Map.of("id", id, "level", section.level() - 1, "title", heading.result()));
        Visitor.super.visitSection(section);
    }

    @Override
    public void visitOpenBlock(final OpenBlock block) {
        final String caption = block.options().get("title");
        if (caption != null) {
            text.append(caption).append(' ');
        }
        Visitor.super.visitOpenBlock(block);
    }

    @Override
    public void visitElement(final Element element) {
        // Read inline content as a unit so punctuation stays attached to links and code.
        // The visitor walks containers such as sections, lists and tables.
        final String value = sibling.plainText(element, context);
        if (value.isEmpty()) {
            Visitor.super.visitElement(element);
        } else {
            text.append(value).append(' ');
        }
    }

    private void addEntry() {
        index.add(Json.createObjectBuilder().add("title", title)
                .add("text", text.toString().replaceAll("\\s+", " ").trim()).add("url", url + anchor));
        text.setLength(0);
    }

    @Override
    public List<Map<String, Object>> result() {
        return sections;
    }
}

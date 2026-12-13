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

import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.PropertyNamingStrategy;
import jakarta.json.bind.config.PropertyOrderStrategy;

final class BindingExamples {
    private BindingExamples() {
        // Utility class
    }

    static List<Map<String, Object>> render() throws Exception {
        final List<Map<String, Object>> outputs = new ArrayList<>();
        for (final boolean snake : new boolean[]{true, false}) {
            for (final boolean nulls : new boolean[]{false, true}) {
                final String strategy = snake ? PropertyNamingStrategy.LOWER_CASE_WITH_UNDERSCORES : PropertyNamingStrategy.IDENTITY;
                final JsonbConfig config = new JsonbConfig()
                        .withFormatting(true)
                        .withPropertyOrderStrategy(PropertyOrderStrategy.LEXICOGRAPHICAL)
                        .withNullValues(nulls)
                        .withPropertyNamingStrategy(strategy);
                try (var jsonb = JsonbBuilder.create(config)) {
                    outputs.add(Map.of("options", snake + "-" + nulls, "active", snake && !nulls,
                            "nulls", nulls, "strategy", strategy, "json", jsonb.toJson(new Book())));
                }
            }
        }
        return outputs;
    }

    public static final class Book {
        public String getAuthor() {
            return "Frank Herbert";
        }

        public int getReleaseYear() {
            return 1965;
        }

        public String getSubtitle() {
            return null;
        }

        public String getTitle() {
            return "Dune";
        }
    }
}

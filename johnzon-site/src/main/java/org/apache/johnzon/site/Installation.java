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

import java.util.Map;
import java.util.StringJoiner;

final class Installation {
    private final StringJoiner maven = new StringJoiner("\n");
    private final StringJoiner gradle = new StringJoiner("\n", "dependencies {\n", "\n}");

    private Installation() {
        // One set of dependencies per API
    }

    static Map<String, Object> example(final String api, final Map<String, String> config) {
        final boolean jsonb = "jsonb".equals(api);
        final Installation example = new Installation();
        example.add("org.apache.johnzon", "johnzon-" + api, config.get("release"));
        example.add("jakarta.json", "jakarta.json-api", config.get("jsonp"));
        if (jsonb) {
            example.add("jakarta.json.bind", "jakarta.json.bind-api", config.get("jsonb"));
        }
        return Map.of("api", api, "label", jsonb ? "JSON-B" : "JSON-P", "jsonb", jsonb,
                "maven", example.maven.toString(), "gradle", example.gradle.toString());
    }

    private void add(final String group, final String artifact, final String version) {
        maven.add(dependency(group, artifact, version));
        gradle.add("    implementation(\"" + group + ":" + artifact + ":" + version + "\")");
    }

    static String dependency(final String group, final String artifact, final String version) {
        return "<dependency>\n  <groupId>" + group + "</groupId>\n  <artifactId>" + artifact
                + "</artifactId>\n  <version>" + version + "</version>\n</dependency>";
    }
}

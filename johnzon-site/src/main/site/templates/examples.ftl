<#--
  Licensed to the Apache Software Foundation (ASF) under one
  or more contributor license agreements.  See the NOTICE file
  distributed with this work for additional information
  regarding copyright ownership.  The ASF licenses this file
  to you under the Apache License, Version 2.0 (the
  "License"); you may not use this file except in compliance
  with the License.  You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing,
  software distributed under the License is distributed on an
  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  KIND, either express or implied.  See the License for the
  specific language governing permissions and limitations
  under the License.
-->
<#assign bindJava>import jakarta.json.bind.JsonbBuilder;
import java.util.Map;

class Example {
    public static void main(String[] args) throws Exception {
        try (var jsonb = JsonbBuilder.create()) {
            var book = Map.of("title", "Dune");
            System.out.println(jsonb.toJson(book));
            // {"title":"Dune"}
        }
    }
}</#assign>
<#assign parseJava>import jakarta.json.Json;
import java.io.StringReader;

class Example {
    public static void main(String[] args) {
        var input = new StringReader("{\"title\":\"Dune\"}");
        try (var reader = Json.createReader(input)) {
            var book = reader.readObject();
            System.out.println(book.getString("title"));
            // Dune
        }
    }
}</#assign>
<div class="examples">
  <div class="code-head">
    <div class="formats" role="group" aria-label="Example">
      <button type="button" data-format="xml" aria-pressed="true">Maven</button>
      <button type="button" data-format="kotlin" aria-pressed="false">Gradle</button>
      <button type="button" data-format="java" aria-pressed="false">Java example</button>
    </div>
    <@copy/>
  </div>
  <#list ["jsonb", "core"] as api>
    <#assign deps = [["org.apache.johnzon", "johnzon-" + api, config.release], ["jakarta.json","jakarta.json-api",config.jsonp]]>
    <#if api == "jsonb"><#assign deps += [["jakarta.json.bind","jakarta.json.bind-api",config.jsonb]]></#if>
    <#assign xml><#list deps as dep><dependency>
  <groupId>${dep[0]}</groupId>
  <artifactId>${dep[1]}</artifactId>
  <version>${dep[2]}</version>
</dependency><#sep>
</#sep></#list></#assign>
    <#assign gradle>dependencies {
<#list deps as dep>    implementation("${dep?join(':')}")
</#list>}</#assign>
    <#list {"xml":xml, "kotlin":gradle, "java":(api == "jsonb")?then(bindJava, parseJava)} as language, snippet>
      <div data-api="${api}" data-language="${language}"<#if api != "jsonb" || language != "xml"> hidden</#if>>
        <noscript><strong>${(api == "jsonb")?then("JSON-B", "JSON-P")} · ${language}</strong></noscript>
        <pre><code class="language-${language}">${snippet?html}</code></pre>
      </div>
    </#list>
  </#list>
</div>

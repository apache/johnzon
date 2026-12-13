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
<#assign model>public class Book {
    public String author = "Frank Herbert";
    public int releaseYear = 1965;
    public String subtitle = null;
    public String title = "Dune";</#assign>
<section class="binding" aria-label="JSON-B example">
  <div class="panes">
    <div class="sample">
      <div class="file">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M3 9h14v5a6 6 0 0 1-6 6H9a6 6 0 0 1-6-6Zm14 1h2a3 3 0 0 1 0 6h-2M6 2c-2 2 2 2 0 4m4-4c-2 2 2 2 0 4m4-4c-2 2 2 2 0 4"/>
        </svg>
        Book.java
        <@copy/>
      </div>
      <pre><code class="language-java">${model?html}
}</code></pre>
    </div>
    <div class="sample output">
      <div class="file"><@icon "jsonb"/>book.json <@copy/></div>
      <div aria-live="polite" aria-atomic="true">
        <#list [true, false] as snake>
          <#list [false, true] as nulls>
            <#assign options = snake?c + "-" + nulls?c>
            <div data-options="${options}"<#if !snake || nulls> hidden</#if>>
              <pre><code class="language-json">${examples[options]?html}</code></pre>
            </div>
          </#list>
        </#list>
      </div>
    </div>
  </div>
  <div class="binding-controls">
    <label><input type="checkbox" name="snake" role="switch" checked>Snake case</label>
    <label><input type="checkbox" name="nulls" role="switch">Include nulls</label>
    <button type="button" class="source-toggle" aria-expanded="false" aria-controls="full-source">
      <@icon "code"/><span>View full example</span>
    </button>
  </div>
  <div class="sample full-source" id="full-source" hidden>
    <div class="file">Book.java <@copy/></div>
    <#list [true, false] as snake>
      <#list [false, true] as nulls>
        <#assign options = snake?c + "-" + nulls?c>
        <div data-options="${options}"<#if !snake || nulls> hidden</#if>>
          <pre><code class="language-java">import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import jakarta.json.bind.config.PropertyNamingStrategy;
import jakarta.json.bind.config.PropertyOrderStrategy;

${model}

    public static void main(String[] args) throws Exception {
        var config = new JsonbConfig()
            .withFormatting(true)
            .withPropertyOrderStrategy(PropertyOrderStrategy.LEXICOGRAPHICAL)
            .withNullValues(${nulls?c})
            .withPropertyNamingStrategy(PropertyNamingStrategy.${snake?then("LOWER_CASE_WITH_UNDERSCORES", "IDENTITY")});

        try (var jsonb = JsonbBuilder.create(config)) {
            System.out.println(jsonb.toJson(new Book()));
        }
    }
}</code></pre>
        </div>
      </#list>
    </#list>
    <a class="more" href="#quickstart">Get the dependencies <@icon "arrow"/></a>
  </div>
</section>

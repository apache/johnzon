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
<#include "icons.ftl">
<#assign navigation = {"docs":"Documentation", "download":"Download", "community":"Community", "security":"Security"}>
<#assign guides = {"guide":"docs/", "core":"docs/core/", "mapper":"docs/mapper/", "jsonb":"docs/jsonb/", "jaxrs":"docs/jaxrs/", "websocket":"docs/websocket/", "extras":"docs/extras/"}>
<#assign uri = (content.uri)!''>
<#assign home = template == "index.ftl">
<#assign docs = uri?starts_with("docs/")>
<#macro guideLinks>
  <ul>
    <#list guides as id, path>
      <li><a href="${root}/${path}"<#if uri == path> aria-current="page"</#if>><@icon id/> ${pagesByUri[path].title?html}</a></li>
    </#list>
    <li class="docs-nav-ext"><a href="${javadoc?html}">Javadoc <@icon "external"/></a></li>
  </ul>
</#macro>
<#macro sections>
  <ul>
    <#list content.sections as section>
      <li class="level-${section.level}"><a href="#${section.id}">${section.title}</a></li>
    </#list>
  </ul>
</#macro>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><#if home>Apache Johnzon — JSON-P and JSON-B for Java<#else>${((content.title)!'Page not found')?html} — Apache Johnzon</#if></title>
  <meta name="description" content="${((content.description)!'Use Apache Johnzon for JSON Processing (JSON-P) and JSON Binding (JSON-B) in Java. Find Maven dependencies, code examples and API documentation.')?html}">
  <#if template == "error404.ftl" || root?has_content>
  <meta name="robots" content="noindex">
  <#else>
  <link rel="canonical" href="${siteUrl}${uri?html}">
  </#if>
  <meta name="color-scheme" content="light dark">
  <script>
    // Apply a saved preference before the first paint. Otherwise CSS follows the system.
    try {
      const theme = localStorage.getItem('johnzon-theme');
      if (theme === 'light' || theme === 'dark') document.documentElement.dataset.theme = theme;
    } catch { /* Storage may be disabled. */ }
  </script>
  <link rel="stylesheet" href="${root}/css/main.css">
  <link rel="icon" type="image/png" sizes="32x32" href="${root}/img/favicon-32x32.png">
  <link rel="icon" type="image/png" sizes="16x16" href="${root}/img/favicon-16x16.png">
  <link rel="shortcut icon" href="${root}/favicon.ico">
</head>
<body<#if home> class="home"</#if>>
<a class="skip" href="#main">Skip to content</a>
<header class="site-header">
  <nav class="site-nav container" aria-label="Main">
    <a class="brand" href="${root}/">
      <img src="${root}/img/asf.svg" width="1000" height="525" alt="The ASF — Apache Johnzon home">
    </a>
    <ul class="nav-links">
      <#list navigation as path, name>
      <li><a href="${root}/${path}/"<#if uri == path + "/"> aria-current="page"<#elseif uri?starts_with(path + "/")> aria-current="true"</#if>>${name}</a></li>
      </#list>
    </ul>
    <button class="search-open" aria-label="Search documentation" aria-keyshortcuts="/" aria-haspopup="dialog">
      <@icon "search"/><span>Search docs</span><kbd>/</kbd>
    </button>
    <button class="theme-toggle" type="button" aria-label="Dark theme">
      <@icon "moon"/><@icon "sun"/>
    </button>
    <a class="github" href="https://github.com/apache/johnzon" aria-label="Apache Johnzon on GitHub"><img src="${root}/vendor/github/GitHub_Invertocat_Black.svg" width="98" height="96" alt=""></a>
    <button class="menu-open" aria-controls="site-menu" aria-haspopup="dialog">Menu <@icon "menu"/></button>
  </nav>
</header>
<dialog id="site-menu" class="site-menu" aria-label="Site menu">
  <div class="menu-head">
    <a href="${root}/">Apache Johnzon</a>
    <button aria-label="Close menu" autofocus><@icon "close"/></button>
  </div>
  <nav class="menu-guides" aria-label="Documentation">
    <strong>Documentation</strong>
    <@guideLinks/>
  </nav>
  <nav class="menu-project" aria-label="Project">
    <strong>Project</strong>
    <#list navigation as path, name>
      <#if path != "docs">
        <a href="${root}/${path}/"<#if uri == path + "/"> aria-current="page"</#if>>${name}</a>
      </#if>
    </#list>
    <a href="https://github.com/apache/johnzon">GitHub <@icon "external"/></a>
  </nav>
</dialog>
<dialog class="search-dialog" aria-label="Search documentation" data-index="${root}/search.json">
  <div class="search-input">
    <@icon "search"/>
    <input autofocus type="text" inputmode="search" aria-label="Search documentation" placeholder="Search guides and properties" autocomplete="off" spellcheck="false">
    <button type="button" aria-label="Close search"><@icon "close"/></button>
  </div>
  <div class="results" aria-live="polite">
    <#list pagesByUri as path, page>
    <a href="${root}/${path}"><strong>${page.title?html}</strong><span>${(page.description!'')?html}</span></a>
    </#list>
  </div>
</dialog>
<main id="main">
<#include template>
</main>
<footer class="site-footer">
  <div class="footer-inner container">
    <div class="footer-cols">
      <nav aria-label="Project">
        <h3>Apache Johnzon</h3>
        <ul>
          <li><a href="${root}/docs/">Documentation</a></li>
          <li><a href="${root}/download/">Download</a></li>
          <li><a href="${root}/community/">Community</a></li>
          <li><a href="${root}/security/">Security</a></li>
          <li><a href="${root}/privacy-policy/">Website privacy</a></li>
        </ul>
      </nav>
      <nav aria-label="Resources">
        <h3>Resources</h3>
        <ul>
          <li><a href="https://github.com/apache/johnzon">GitHub</a></li>
          <li><a href="https://issues.apache.org/jira/browse/JOHNZON">Issue tracker</a></li>
          <li><a href="${root}/reports/">Project reports</a></li>
          <li><a href="${root}/vulnerabilities/">Known vulnerabilities</a></li>
          <li><a href="${javadoc?html}">Javadoc</a></li>
        </ul>
      </nav>
      <nav aria-label="Apache Software Foundation">
        <h3>The Apache Software Foundation</h3>
        <ul>
          <li><a href="https://www.apache.org/">Foundation</a></li>
          <li><a href="https://www.apache.org/licenses/">License</a></li>
          <li><a href="https://www.apache.org/events/current-event.html">Events</a></li>
          <li><a href="https://www.apache.org/foundation/sponsorship.html">Sponsorship</a></li>
          <li><a href="https://www.apache.org/foundation/thanks.html">Thanks</a></li>
          <li><a href="https://www.apache.org/security/">Security</a></li>
          <li><a href="https://privacy.apache.org/policies/privacy-policy-public.html">ASF privacy policy</a></li>
        </ul>
      </nav>
    </div>
    <div class="footer-legal">
      <img src="${root}/img/feather.svg" alt="ASF oak leaf">
      <p class="trademark">
        Copyright © 2014–${.now?string("yyyy")} The Apache Software Foundation, licensed under the
        <a href="https://www.apache.org/licenses/LICENSE-2.0">Apache License, Version 2.0</a>.<br>
        Apache Johnzon, Johnzon, Apache, the ASF logo, and the Apache Johnzon project logo
        are trademarks of The Apache Software Foundation.
        All other marks mentioned may be trademarks or registered trademarks of their respective owners.
      </p>
    </div>
  </div>
</footer>

<#list ["core", "markup", "clike", "java", "json", "kotlin"] as component>
<script src="${root}/vendor/prism/prism-${component}.min.js" data-manual defer></script>
</#list>
<script src="${root}/js/site.js" defer></script>
</body>
</html>

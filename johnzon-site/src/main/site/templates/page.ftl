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
<#if docs>
  <#list guides as id, path>
    <#if uri == path && id != "guide" && id != "extras">
      <#assign artifact = "johnzon-" + id>
      <#assign nextPath = guides?values[id?index + 1]>
    </#if>
  </#list>
<div class="docs-grid container">
  <div class="docs-sidebar">
    <nav class="docs-nav" aria-label="Documentation">
      <p class="docs-nav-root">Documentation</p>
      <@guideLinks/>
    </nav>
    <#if content.sections?has_content>
    <nav class="section-links" aria-label="On this page">
      <strong>On this page</strong>
      <@sections/>
    </nav>
    </#if>
  </div>
  <div class="guide-tools">
    <a href="${root}/docs/"><@icon "guide"/> Documentation</a>
    <#if content.sections?has_content>
    <button class="outline-open" aria-controls="page-outline" aria-haspopup="dialog"><@icon "list"/> On this page</button>
    <dialog class="site-menu" id="page-outline" aria-label="On this page">
      <div class="menu-head">
        <span>${content.title?html}</span>
        <button aria-label="Close outline" autofocus><@icon "close"/></button>
      </div>
      <nav class="menu-outline" aria-label="On this page">
        <strong>On this page</strong>
        <@sections/>
      </nav>
    </dialog>
    </#if>
  </div>
</#if>
<template id="copy-control"><@copy/></template>
<article class="${docs?then('guide', 'page-single container')}">
  <header class="prose">
    <h1>${content.title?html}</h1>
    <#if artifact??>
      <#assign dependency><dependency>
  <groupId>org.apache.johnzon</groupId>
  <artifactId>${artifact}</artifactId>
  <version>${config.release}</version>
</dependency></#assign>
      <p class="artifact-line"><code>org.apache.johnzon:${artifact}:${config.release}</code> <@copy dependency/></p>
    </#if>
  </header>
  <div class="prose">
    <#assign body = content.body>
    <#if uri == "docs/">
      <#assign setup><div class="setup"><#include "selector.ftl"><#include "examples.ftl"></div></#assign>
      <#assign versions><#include "versions.ftl"></#assign>
      <#assign body = body?replace("<!-- setup -->", setup)?replace("<!-- versions -->", versions)>
    <#elseif uri == "download/">
      <#include "release.ftl">
      <#assign current><@release config.release/></#assign>
      <#assign legacy><@release config.legacy/></#assign>
      <#assign body = body?replace("<!-- current -->", current)?replace("<!-- legacy -->", legacy)>
    </#if>
    ${body}
    <#if nextPath??>
      <p class="next-link"><a href="${root}/${nextPath}">${pagesByUri[nextPath].title?html} <@icon "arrow"/></a></p>
    </#if>
  </div>
</article>
<#if docs>
</div>
</#if>

/*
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
*/
import Prism from 'prismjs/components/prism-core.js';
import 'prismjs/components/prism-markup.js';
import 'prismjs/components/prism-clike.js';
import 'prismjs/components/prism-java.js';
import 'prismjs/components/prism-json.js';
import 'prismjs/components/prism-kotlin.js';

// The binding demo highlights each line separately for field matching.
Prism.manual = true;

const themeToggle = document.querySelector('.theme-toggle');
const systemDark = window.matchMedia('(prefers-color-scheme: dark)');
function syncThemeButton() {
  const theme = document.documentElement.dataset.theme;
  const dark = theme ? theme === 'dark' : systemDark.matches;
  themeToggle.setAttribute('aria-pressed', String(dark));
  themeToggle.title = dark ? 'Switch to light theme' : 'Switch to dark theme';
}
themeToggle.addEventListener('click', () => {
  const theme = themeToggle.getAttribute('aria-pressed') === 'true' ? 'light' : 'dark';
  document.documentElement.dataset.theme = theme;
  try {
    localStorage.setItem('johnzon-theme', theme);
  } catch { /* The switch still works for this page. */ }
  syncThemeButton();
});
systemDark.addEventListener('change', syncThemeButton);
syncThemeButton();

// Keep bookmarks to the old single-page guide and security advisories working.
const oldSections = new Map([
  ['Status', 'docs/'],
  ['Get_started', 'docs/#add-johnzon-to-your-build'],
  ['Core_.28stable.29', 'docs/core/'],
  ['Johnzon_Factory_Configurations', 'docs/core/#factory-configuration'],
  ['JsonGeneratorFactory', 'docs/core/#jsongeneratorfactory'],
  ['JsonParserFactory_and_JsonReaderFactory', 'docs/core/#jsonparserfactory-and-jsonreaderfactory'],
  ['JSON-P_Strict_Compliance_.28stable.29', 'docs/core/#json-pointer-and--'],
  ['Mapper_.28stable.29', 'docs/mapper/'],
  ['AccessMode', 'docs/mapper/#access-modes'],
  ['Mapping_java.lang.Class', 'docs/mapper/#mapping-javalangclass'],
  ['JAX-RS_.28stable.29', 'docs/jaxrs/'],
  ['TomEE_Configuration', 'docs/jaxrs/#tomee-configuration'],
  ['JSON-B_.28JSON-B_3.0_compliant.29', 'docs/jsonb/'],
  ['Integration_with_JsonValue', 'docs/jsonb/#integration-with-jsonvalue'],
  ['Websocket', 'docs/websocket/'],
  ['JSON-P_integration', 'docs/websocket/#codecs'],
  ['Mapper_integration', 'docs/websocket/#mapper-endpoints'],
  ['JSON-B_integration', 'docs/websocket/#codecs'],
  ['Sample', 'docs/websocket/#json-p-endpoints'],
  ['JSON-P_Samples', 'docs/websocket/#json-p-endpoints'],
  ['WebSocket_Samples', 'docs/websocket/#mapper-endpoints'],
  ['JSON-B_Extra', 'docs/extras/#json-b-extras'],
  ['Polymorphism', 'docs/extras/#json-b-extras'],
  ['JSON_Schema', 'docs/extras/#json-schema'],
  ['Fail_fast_validation', 'docs/extras/#fail-fast-validation'],
  ['JSON_Logic', 'docs/extras/#json-logic'],
  ['OSGi_JAX-RS_Whiteboard', 'docs/extras/#osgi-jax-rs-whiteboard'],
  ['JAX-RS_JSON-B', 'docs/extras/#jax-rs-json-b'],
  ['CDI', 'docs/extras/#cdi'],
  ['Implicit_Extensions', 'docs/extras/#implicit-extensions'],
  ['BigInteger_and_Java', 'security/#biginteger-and-bigdecimal'],
  ['BigDecimal_and_BigInteger', 'security/#biginteger-and-bigdecimal'],
  ['JSON_Schema_validation', 'security/#json-schema-validation'],
  ['Maven_Dependencies', 'download/#maven-dependencies'],
  ['KEYS_for_verifying_Apache_releases', 'download/#verifying-releases'],
  ['Johnzon-2.x', 'download/#johnzon-2x'],
  ['Binaries', 'download/#johnzon-2x'],
  ['Source', 'download/#johnzon-2x'],
  ['Johnzon-1.3.x', 'download/#johnzon-13x'],
  ['Johnzon-1.0.x', 'download/#older-releases'],
  ['APIs_for_Johnzon-2.x_.28Jakarta_EE_10.2B.2B.29', 'download/#maven-dependencies'],
  ['APIs_for_Johnzon-1.2.x_and_1.3.x_.28JavaEE_8.29', 'download/#johnzon-13x'],
  ['a.40JohnzonIgnore', 'docs/mapper/#johnzonignore'],
  ['a.40JohnzonConverter', 'docs/mapper/#johnzonconverter'],
  ['a.40JohnzonProperty', 'docs/mapper/#johnzonproperty'],
  ['a.40JohnzonAny', 'docs/mapper/#johnzonany'],
  ['CVE-2026-71253:_ClassConverter_loads_.26_static-initializes_an_attacker-named_class_from_untrusted_JSON', 'vulnerabilities/#cve-2026-71253'],
  ['CVE-2023-33008:_Prevent_inefficient_internal_conversion_from_BigDecimal_at_large_scale', 'vulnerabilities/#cve-2023-33008'],
]);
const destination = oldSections.get(location.hash.slice(1));
if (destination) {
  location.replace(new URL(destination, document.querySelector('.brand').href));
}

// Enhance the AsciiDoc listings with the same copy control as the examples.
for (const listing of document.querySelectorAll('.listingblock')) {
  const code = listing.querySelector('pre code');
  if (!code) continue;
  const header = document.createElement('div');
  header.className = 'code-head';
  const label = document.createElement('span');
  label.textContent = (code.dataset.lang || '').toUpperCase();
  header.append(label, document.querySelector('#copy-control').content.cloneNode(true));
  listing.classList.add('codebox');
  listing.prepend(header);
}

/* Highlight code locally. Keep a span per line for field matching and line numbers. */
for (const code of document.querySelectorAll('pre code')) {
  const language = code.dataset.lang || code.className.replace('language-', '');
  const grammar = Prism.languages[language];
  const text = code.textContent.trimEnd();
  if (code.closest('.panes, .examples')) {
    code.replaceChildren();
    for (const [index, line] of text.split('\n').entries()) {
      if (index) code.append('\n');
      const span = document.createElement('span');
      span.className = 'line';
      if (grammar) span.innerHTML = Prism.highlight(line, grammar, language);
      else span.textContent = line;
      code.append(span);
    }
  } else if (grammar) {
    code.innerHTML = Prism.highlight(text, grammar, language);
  }
}

document.querySelectorAll('.copy-btn').forEach(button => {
  const label = button.querySelector('span');
  const original = label.textContent;
  let timeout;
  button.addEventListener('click', async () => {
    const source = button.closest('.artifact-line, .codebox, .examples, .sample');
    const active = source.querySelector('[data-api]:not([hidden]), [data-options]:not([hidden])');
    const code = (active || source).querySelector('code');
    clearTimeout(timeout);
    try {
      await navigator.clipboard.writeText(button.dataset.copy || code.textContent.trimEnd());
      label.textContent = 'Copied';
      button.classList.add('done');
    } catch {
      // Keep the full Maven snippet available even when clipboard access is blocked.
      if (button.dataset.copy) code.textContent = button.dataset.copy;
      window.getSelection().selectAllChildren(code);
      label.textContent = 'Selected';
    }
    timeout = setTimeout(() => {
      label.textContent = original;
      button.classList.remove('done');
    }, 2000);
  });
});

const binding = document.querySelector('.binding');
if (binding) {
  const snake = binding.querySelector('[name="snake"]');
  const nulls = binding.querySelector('[name="nulls"]');
  const toggle = binding.querySelector('.source-toggle');
  const source = document.getElementById('full-source');

  function updateBinding() {
    const selection = `${snake.checked}-${nulls.checked}`;
    binding.querySelectorAll('[data-options]').forEach(example => {
      example.hidden = example.dataset.options !== selection;
    });
  }
  // Hover either side to trace a field through the naming strategy.
  const lines = binding.querySelectorAll('.panes .line');
  for (const line of lines) {
    const field = line.textContent.match(/\b(author|release_?year|subtitle|title)\b/i);
    if (!field) continue;
    line.dataset.field = field[0].toLowerCase().replace('_', '');
    line.addEventListener('pointerenter', () => {
      for (const other of lines) {
        other.classList.toggle('paired', other.dataset.field === line.dataset.field);
      }
    });
    line.addEventListener('pointerleave', () => {
      for (const other of lines) other.classList.remove('paired');
    });
  }
  binding.querySelector('.full-source a').addEventListener('click', () => {
    const install = document.getElementById('quickstart');
    install.querySelector('[value="jsonb"]').click();
    if (install.querySelector('[data-format="java"][aria-pressed="true"]')) {
      install.querySelector('[data-format="xml"]').click();
    }
  });
  binding.addEventListener('change', updateBinding);
  updateBinding();
  toggle.addEventListener('click', () => {
    source.hidden = !source.hidden;
    toggle.setAttribute('aria-expanded', String(!source.hidden));
    toggle.querySelector('span').textContent = source.hidden ? 'View full example' : 'Hide full example';
    if (!source.hidden && source.getBoundingClientRect().top > window.innerHeight - 140) {
      toggle.scrollIntoView({block: 'center'});
    }
  });
}

document.querySelectorAll('.setup').forEach(setup => {
  const formats = setup.querySelectorAll('[data-format]');
  function update(format) {
    const api = setup.querySelector('input:checked').value;
    formats.forEach(button => button.setAttribute('aria-pressed', button.dataset.format === format));
    setup.querySelectorAll('[data-api]').forEach(panel => {
      panel.hidden = panel.dataset.api !== api || panel.dataset.language !== format;
    });
  }
  formats.forEach(button => button.addEventListener('click', () => update(button.dataset.format)));
  function refresh() {
    update(setup.querySelector('[aria-pressed=true]').dataset.format);
  }
  setup.addEventListener('change', refresh);
  refresh();
});

// Keep the site menu and the current guide's outline independently accessible.
const compact = window.matchMedia('(max-width: 57rem)');
document.querySelectorAll('.menu-open, .outline-open').forEach(button => {
  const panel = document.getElementById(button.getAttribute('aria-controls'));
  button.addEventListener('click', () => {
    panel.showModal();
    panel.scrollTop = 0;
  });
  panel.addEventListener('click', event => {
    if (event.target === panel || event.target.closest('button, a')) panel.close();
  });
  compact.addEventListener('change', () => panel.close());
});

// Search the current release locally. Page titles also work if the index is unavailable.
const dialog = document.querySelector('.search-dialog');
const query = dialog.querySelector('input');
const results = dialog.querySelector('.results');
const pages = Array.from(results.querySelectorAll('a'), link => ({
  url: link.href,
  title: link.querySelector('strong').textContent,
  text: link.querySelector('span').textContent
}));
let sections;
let loading = false;

function renderResults() {
  const term = query.value.trim().toLowerCase();
  const matches = [];
  for (const entry of (term && sections) || pages) {
    const title = entry.title.toLowerCase();
    const offset = entry.text.toLowerCase().indexOf(term);
    if (!title.includes(term) && offset < 0) continue;
    const rank = title === term ? 0 : title.startsWith(term) ? 1 : title.includes(term) ? 2 : 3;
    matches.push({entry, offset, rank});
  }

  results.replaceChildren();
  results.scrollTop = 0;
  if (!matches.length) {
    const message = document.createElement('p');
    message.textContent = sections ? 'No matches. Try an API name or property.'
      : loading ? 'Searching the guides…' : 'Full-text search is unavailable. Try a page title.';
    results.append(message);
    return;
  }
  matches.sort((a, b) => a.rank - b.rank);
  for (const {entry, offset} of matches) {
    const link = document.createElement('a');
    link.href = entry.url;
    const title = document.createElement('strong');
    title.textContent = entry.title;
    link.append(title);
    if (term && offset >= 0) {
      const start = offset > 35 ? entry.text.lastIndexOf(' ', offset - 20) + 1 : 0;
      const match = document.createElement('mark');
      const end = offset + term.length;
      match.textContent = entry.text.slice(offset, end);
      link.append((start ? '… ' : '') + entry.text.slice(start, offset), match,
        entry.text.slice(end, end + 80) + (entry.text.length > end + 80 ? '…' : ''));
    } else {
      link.append(entry.text.slice(0, 115).trim() + (entry.text.length > 115 ? '…' : ''));
    }
    results.append(link);
  }
}

async function openSearch() {
  query.value = '';
  renderResults();
  dialog.showModal();
  if (sections || loading) return;
  loading = true;
  try {
    const response = await fetch(dialog.dataset.index);
    if (!response.ok) return;
    sections = await response.json();
  } catch {
    // Page links are also available in the static HTML.
  } finally {
    loading = false;
    if (dialog.open && query.value) renderResults();
  }
}

document.querySelector('.search-open').addEventListener('click', openSearch);
query.addEventListener('input', renderResults);
dialog.querySelector('button').addEventListener('click', () => dialog.close());
dialog.addEventListener('click', event => {
  if (event.target === dialog || event.target.closest('a')) dialog.close();
});
dialog.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    event.preventDefault();
    dialog.close();
    return;
  }
  if (event.target === query && event.key === 'Enter') {
    results.querySelector('a')?.click();
  }
  if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
    event.preventDefault();
    if (event.target === query) {
      results.querySelector(event.key === 'ArrowUp' ? 'a:last-child' : 'a')?.focus();
    } else if (event.key === 'ArrowDown') {
      event.target.nextElementSibling?.focus();
    } else {
      (event.target.previousElementSibling || query).focus();
    }
  }
});
document.addEventListener('keydown', event => {
  if (event.key !== '/' || event.altKey || event.ctrlKey || event.metaKey || document.querySelector('dialog[open]')) return;
  if (event.target.matches('input, textarea, [contenteditable]')) return;
  event.preventDefault();
  openSearch();
});

// Indicate the section currently at the top of a guide.
const sectionLinks = Array.from(document.querySelectorAll('.section-links a, .chapter-nav a[href^="#"]'));
if (sectionLinks.length) {
  const mobileLinks = document.querySelectorAll('.menu-outline a');
  const headings = sectionLinks.map(link => document.getElementById(decodeURIComponent(link.hash.slice(1))));
  let current = -1;
  let threshold;
  function setThreshold() {
    threshold = parseFloat(getComputedStyle(document.documentElement).scrollPaddingTop) + 10;
    trackHeading();
  }
  function trackHeading() {
    let index = headings.length - 1;
    while (index >= 0 && (!headings[index] || headings[index].getBoundingClientRect().top > threshold)) index--;
    if (current === index) return;
    for (const links of [sectionLinks, mobileLinks]) {
      links[current]?.removeAttribute('aria-current');
      links[index]?.setAttribute('aria-current', 'location');
    }
    current = index;
  }
  window.addEventListener('scroll', trackHeading, {passive: true});
  window.addEventListener('resize', setThreshold);
  setThreshold();
}

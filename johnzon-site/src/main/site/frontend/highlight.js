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
import { parseHTML } from 'linkedom';
import Prism from 'prismjs';
import loadLanguages from 'prismjs/components/index.js';

loadLanguages(['java', 'json', 'kotlin']);

export function highlight(html) {
  const { document } = parseHTML(html);
  const header = document.querySelector('#listing-header');

  for (const code of document.querySelectorAll('pre code')) {
    const listing = code.closest('.listingblock');
    if (listing) {
      const toolbar = header.content.cloneNode(true);
      toolbar.querySelector('.code-head > span').textContent = (code.dataset.lang || '').toUpperCase();
      listing.prepend(toolbar);
    }

    const language = Prism.util.getLanguage(code);
    const grammar = Prism.languages[language];
    if (!grammar) continue;

    const render = source => Prism.highlight(source, grammar, language);
    const text = code.textContent.trimEnd();
    // Field matching and line numbers need a span per line.
    code.innerHTML = code.closest('.panes, .examples')
      ? text.split('\n').map(line => `<span class="line">${render(line)}</span>`).join('\n')
      : render(text);
  }
  header?.remove();
  return document.toString();
}

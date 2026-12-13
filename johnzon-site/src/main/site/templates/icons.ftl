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
<#macro icon name>
<svg class="icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
  <#if name == "arrow"><path d="M4 12h16m-7-7 7 7-7 7"/>
  <#elseif name == "external"><path d="M6 18 18 6M6 6h12v12"/>
  <#elseif name == "download"><path d="M12 3v12m-5-5 5 5 5-5M4 15v4a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-4"/>
  <#elseif name == "copy"><rect x="8" y="8" width="12" height="13" rx="2"/><path d="M15 5V4a1 1 0 0 0-1-1H5a2 2 0 0 0-2 2v10a1 1 0 0 0 1 1h1"/>
  <#elseif name == "guide"><path d="M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14"/>
  <#elseif name == "mapper"><path d="m3 7 9-5 9 5-9 5zM3 12l9 5 9-5M3 17l9 5 9-5"/>
  <#elseif name == "jaxrs"><path d="M3 7h17l-4-4M21 17H4l4 4"/>
  <#elseif name == "websocket"><path d="M2 12h5l3-9 4 18 3-9h5"/>
  <#elseif name == "extras"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><path d="M14 17.5h7M17.5 14v7"/>
  <#elseif name == "code"><path d="m7 7-5 5 5 5M17 7l5 5-5 5M14 4l-4 16"/>
  <#elseif name == "moon"><path d="M20.9 13A9 9 0 0 1 11 3.1a9 9 0 1 0 9.9 9.9Z"/>
  <#elseif name == "sun"><circle cx="12" cy="12" r="4.25"/><path d="M12 1.5v2.25M12 20.25v2.25M1.5 12h2.25M20.25 12h2.25M4.6 4.6l1.6 1.6m11.6 11.6 1.6 1.6M4.6 19.4l1.6-1.6M17.8 6.2l1.6-1.6"/>
  <#elseif name == "menu"><path d="M3 5h18M3 12h18M3 19h18"/>
  <#elseif name == "list"><path d="M8 5h13M8 12h13M8 19h13M3 5h.1M3 12h.1M3 19h.1"/>
  <#elseif name == "search"><circle cx="10.5" cy="10.5" r="7"/><path d="m16 16 5 5"/>
  <#elseif name == "close"><path d="m5 5 14 14m0-14L5 19"/>
  <#elseif name == "jsonb"><path d="M9 3H8a2 2 0 0 0-2 2v4a3 3 0 0 1-3 3 3 3 0 0 1 3 3v4a2 2 0 0 0 2 2h1m6-18h1a2 2 0 0 1 2 2v4a3 3 0 0 0 3 3 3 3 0 0 0-3 3v4a2 2 0 0 1-2 2h-1"/>
  <#elseif name == "core"><path d="M3 6h9m4 0h5M3 12h3m4 0h11M3 18h11m4 0h3"/>
  </#if>
</svg>
</#macro>

<#macro copy dependency="">
<button type="button" class="copy-btn"<#if dependency?has_content> data-copy="${dependency?html}"</#if>>
  <@icon "copy"/><span aria-live="polite"><#if dependency?has_content>Copy Maven dependency<#else>Copy</#if></span>
</button>
</#macro>

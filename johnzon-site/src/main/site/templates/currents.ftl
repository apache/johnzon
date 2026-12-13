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
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1600 650" preserveAspectRatio="none" fill="none">
  <defs>
    <linearGradient id="copper">
      <stop stop-color="#f57939"/>
      <stop offset=".38" stop-color="#ffac59"/>
      <stop offset=".72" stop-color="#ffc589"/>
      <stop offset="1" stop-color="#fe795c" stop-opacity=".25"/>
    </linearGradient>
    <linearGradient id="azure">
      <stop stop-color="#2881ed"/>
      <stop offset=".45" stop-color="#50efff"/>
      <stop offset=".73" stop-color="#39b2ff"/>
      <stop offset="1" stop-color="#46adff" stop-opacity=".25"/>
    </linearGradient>
  </defs>
  <#-- Interpolate the control points of each strand. -->
  <#list ["copper","azure"] as side>
    <g stroke="url(#${side})"<#if side == "azure"> transform="translate(1600 0) scale(-1 1)"</#if>>
      <#list 0..44 as i>
        <#assign t = i / 44, s = t*t>
        <path opacity="${(0.32 + 0.6*t)?c}" d="M-40 ${(34 + 240*t)?c}
          C${(148 + 82*s)?c} ${(40 + 310*t)?c},
           ${(160 - 90*t)?c} ${(415 - 272*s)?c},
           ${(302 + 24*t)?c} ${(386 - 105*s)?c}
          S${(475 + 65*s)?c} ${(286 + 335*t)?c}, 722 534"/>
      </#list>
      <g opacity=".34" stroke-width=".8">
        <#list 0..16 as i>
          <path d="M-40 ${450 + 14*i} C216 ${214 - 14*i} 360 ${85 + 17*i} 630 575"/>
        </#list>
      </g>
    </g>
  </#list>
</svg>

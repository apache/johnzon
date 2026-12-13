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
<#macro release version>
<#local dir = "johnzon/johnzon-" + version>
<div class="table-wrap">
  <table>
    <thead><tr><th>Johnzon ${version}</th><th>Checksum</th><th>Signature</th></tr></thead>
    <tbody>
      <#list ["apache-johnzon-" + version + "-bin.zip", "johnzon-" + version + "-source-release.zip"] as file>
      <#local url = "https://downloads.apache.org/" + dir + "/" + file>
      <tr>
        <td><a href="https://www.apache.org/dyn/closer.lua/${dir}/${file}">${file}</a></td>
        <td><a href="${url}.sha512" aria-label="SHA-512 for ${file}">SHA-512</a></td>
        <td><a href="${url}.asc" aria-label="PGP signature for ${file}">PGP</a></td>
      </tr>
      </#list>
    </tbody>
  </table>
</div>
</#macro>

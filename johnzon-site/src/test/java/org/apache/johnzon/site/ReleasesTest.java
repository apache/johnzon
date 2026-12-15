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

import java.io.IOException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReleasesTest {
    @Test
    void selectsStableVersionsByNumberWithinEachLine() {
        final String index = "href=\"johnzon-2.10.11/\" href=\"johnzon-2.10.9/\" href=\"johnzon-2.9.12/\" "
                + "href=\"johnzon-2.11.0-RC1/\" href=\"johnzon-2.11.0-SNAPSHOT/\" href=\"johnzon-1.3.2/\"";
        assertEquals("2.10.11", Releases.latest(index, 2));
        assertEquals("1.3.2", Releases.latest(index, 1));
    }

    @Test
    void requiresBothArchivesAndTheirChecksumsAndSignatures() throws IOException {
        final String listing = "href=\"apache-johnzon-2.10.0-bin.zip\" href=\"johnzon-2.10.0-source-release.zip\" "
                + "href=\"apache-johnzon-2.10.0-bin.zip.asc\" href=\"johnzon-2.10.0-source-release.zip.asc\" "
                + "href=\"apache-johnzon-2.10.0-bin.zip.sha512\" href=\"johnzon-2.10.0-source-release.zip.sha512\"";
        Releases.verifyFiles("2.10.0", listing);
        for (final String link : listing.split(" ")) {
            assertThrows(IOException.class, () -> Releases.verifyFiles("2.10.0", listing.replace(link, "")));
        }
    }

    @Test
    void rejectsMissingReleaseLines() {
        assertThrows(IllegalStateException.class, () -> Releases.latest("href=\"johnzon-1.3.2/\"", 2));
    }
}

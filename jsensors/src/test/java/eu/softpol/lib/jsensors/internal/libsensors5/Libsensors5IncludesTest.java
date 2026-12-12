/*
 * Copyright 2024-2026 SOFT-POL
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.softpol.lib.jsensors.internal.libsensors5;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/// Every feature and subfeature type declared in the libsensors header must be in the jextract
/// include list, jextract takes exact names only, so a type added by a newer header is easy to
/// miss. [Libsensors5TypesArchTest] then checks that the included types are mapped.
class Libsensors5IncludesTest {

  private static final Path HEADER = Path.of("..", "lm-sensors", "lib", "sensors.h");
  private static final Path INCLUDES = Path.of("src", "jextract", "libsensors5-includes.txt");

  // enumerator declarations only, e.g. `SENSORS_FEATURE_IN = 0x00,`, not mentions in comments
  private static final Pattern ENUMERATOR = Pattern.compile(
      "(?m)^\\s*(SENSORS_(?:SUB)?FEATURE_\\w+)\\s*[,=]");
  private static final Pattern INCLUDE = Pattern.compile(
      "(?m)^--include-constant\\s+(\\w+)\\s*$");
  // range markers of sensors_feature_type, not types
  private static final Set<String> SKIPPED = Set.of(
      "SENSORS_FEATURE_MAX_MAIN",
      "SENSORS_FEATURE_MAX_OTHER",
      "SENSORS_FEATURE_MAX"
  );

  @Test
  void includes_everyTypeOfHeader() throws IOException {
    // GIVEN
    var declared = matches(ENUMERATOR, Files.readString(HEADER));
    declared.removeAll(SKIPPED);

    // WHEN
    var included = matches(INCLUDE, Files.readString(INCLUDES));

    // THEN
    assertThat(declared).as("Types declared in %s", HEADER).isNotEmpty();
    assertThat(declared).as("Types of %s missing in %s", HEADER, INCLUDES)
        .filteredOn(type -> !included.contains(type))
        .isEmpty();
  }

  private static Set<String> matches(Pattern pattern, String text) {
    var names = new TreeSet<String>();
    var matcher = pattern.matcher(text);
    while (matcher.find()) {
      names.add(matcher.group(1));
    }
    return names;
  }
}

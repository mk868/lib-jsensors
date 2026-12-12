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
package eu.softpol.lib.jsensors.internal;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/// Checks that the GraalVM native image metadata registers every downcall, of the jextract bindings
/// and of the hand-written code (e.g. `free` in [FFMUtil]) - native images can only call native
/// functions with descriptors registered at build time.
class NativeImageMetadataTest {

  private static final Path GENERATED_SOURCES = Path.of("target", "generated-sources", "ffm");
  private static final Path SOURCES = Path.of("src", "main", "java");
  private static final Path METADATA = Path.of("src", "main", "resources", "META-INF",
      "native-image", "eu.soft-pol.lib.jsensors", "jsensors", "reachability-metadata.json");

  private static final Pattern DESCRIPTOR = Pattern.compile(
      "FunctionDescriptor\\.(of|ofVoid)\\(([^)]*)\\)");
  private static final Pattern ARGUMENT_SEPARATOR = Pattern.compile("\\s*,\\s*");
  // jextract and ValueLayout layouts to the JNI canonical layout names (see
  // java.lang.foreign.Linker) of the Linux LP64 data model - libsensors is Linux only. The JNI
  // names keep the result independent of the platform jextract ran on, e.g. size_t is C_LONG on
  // Linux, but C_LONG_LONG on Windows.
  private static final Map<String, String> CANONICAL_TYPES = Map.ofEntries(
      Map.entry("C_BOOL", "jboolean"),
      Map.entry("C_CHAR", "jbyte"),
      Map.entry("C_SHORT", "jshort"),
      Map.entry("C_INT", "jint"),
      Map.entry("C_LONG", "jlong"),
      Map.entry("C_LONG_LONG", "jlong"),
      Map.entry("C_FLOAT", "jfloat"),
      Map.entry("C_DOUBLE", "jdouble"),
      Map.entry("C_POINTER", "void*"),
      Map.entry("JAVA_BOOLEAN", "jboolean"),
      Map.entry("JAVA_BYTE", "jbyte"),
      Map.entry("JAVA_SHORT", "jshort"),
      Map.entry("JAVA_INT", "jint"),
      Map.entry("JAVA_LONG", "jlong"),
      Map.entry("JAVA_FLOAT", "jfloat"),
      Map.entry("JAVA_DOUBLE", "jdouble"),
      Map.entry("ADDRESS", "void*")
  );

  @Test
  void metadata_registersAllDowncalls() throws IOException {
    // GIVEN
    var expected = toMetadata(downcallsIn(GENERATED_SOURCES, SOURCES));

    // WHEN
    var actual = Files.readString(METADATA).replace("\r\n", "\n");

    // THEN
    assertThat(actual)
        .as("%s must register the downcalls in %s and %s", METADATA, GENERATED_SOURCES, SOURCES)
        .isEqualTo(expected);
  }

  private static Set<String> downcallsIn(Path... sourceDirs) throws IOException {
    var downcalls = new TreeSet<String>();
    for (var sourceDir : sourceDirs) {
      downcallsIn(sourceDir, downcalls);
    }
    assertThat(downcalls)
        .as("Downcalls found in %s", Arrays.toString(sourceDirs))
        .isNotEmpty();
    return downcalls;
  }

  private static void downcallsIn(Path sourceDir, Set<String> downcalls) throws IOException {
    try (Stream<Path> files = Files.walk(sourceDir)) {
      for (var file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
        var matcher = DESCRIPTOR.matcher(Files.readString(file));
        while (matcher.find()) {
          var types = Arrays.stream(ARGUMENT_SEPARATOR.split(matcher.group(2).strip()))
              .filter(type -> !type.isEmpty())
              .map(NativeImageMetadataTest::canonicalType)
              .toList();
          if (matcher.group(1).equals("ofVoid")) {
            downcalls.add(toDowncall("void", types));
          } else {
            downcalls.add(toDowncall(types.getFirst(), types.subList(1, types.size())));
          }
        }
      }
    }
  }

  private static String canonicalType(String jextractLayout) {
    var layout = jextractLayout.substring(jextractLayout.lastIndexOf('.') + 1);
    var type = CANONICAL_TYPES.get(layout);
    if (type == null) {
      throw new AssertionError("No canonical type for " + jextractLayout);
    }
    return type;
  }

  private static String toDowncall(String returnType, List<String> parameterTypes) {
    return """
              {
                "returnType": "%s",
                "parameterTypes": [%s]
              }\
        """.formatted(
        returnType,
        parameterTypes.stream().map(type -> '"' + type + '"').collect(joining(", ")));
  }

  private static String toMetadata(Set<String> downcalls) {
    return """
        {
          "foreign": {
            "downcalls": [
        %s
            ]
          }
        }
        """.formatted(String.join(",\n", downcalls));
  }
}

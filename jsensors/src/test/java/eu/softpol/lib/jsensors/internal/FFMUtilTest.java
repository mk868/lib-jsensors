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

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_LONG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import org.junit.jupiter.api.Test;

class FFMUtilTest {

  @Test
  void toNullableString_decodesUtf8() {
    try (var arena = Arena.ofConfined()) {
      // GIVEN: allocateFrom encodes as UTF-8, e.g. a label from sensors.conf
      var segment = arena.allocateFrom("GPU température ±1°C");

      // WHEN-THEN
      assertThat(FFMUtil.toNullableString(segment)).isEqualTo("GPU température ±1°C");
    }
  }

  @Test
  void toNullableString_returnsNullForNullAddress() {
    assertThat(FFMUtil.toNullableString(MemorySegment.NULL)).isNull();
  }

  @Test
  void toNullableString_returnsString() {
    try (var arena = Arena.ofConfined()) {
      assertThat(FFMUtil.toNullableString(arena.allocateFrom("temp1"))).isEqualTo("temp1");
    }
  }

  @Test
  void toNonNullString_returnsString() {
    try (var arena = Arena.ofConfined()) {
      assertThat(FFMUtil.toNonNullString(arena.allocateFrom("temp1"))).isEqualTo("temp1");
    }
  }

  @Test
  void toNonNullString_throwsForNullAddress() {
    assertThatThrownBy(() -> FFMUtil.toNonNullString(MemorySegment.NULL))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void isNull_returnsTrueForNullAddress() {
    assertThat(FFMUtil.isNull(MemorySegment.NULL)).isTrue();
  }

  @Test
  void isNull_returnsFalseForNonNullAddress() {
    try (var arena = Arena.ofConfined()) {
      assertThat(FFMUtil.isNull(arena.allocate(1))).isFalse();
    }
  }

  @Test
  void free_releasesMemoryAllocatedByTheCLibrary() throws Throwable {
    // GIVEN: memory from malloc, like the labels returned by sensors_get_label
    var linker = Linker.nativeLinker();
    var malloc = linker.downcallHandle(linker.defaultLookup().find("malloc").orElseThrow(),
        FunctionDescriptor.of(ADDRESS, JAVA_LONG));
    var memory = (MemorySegment) malloc.invokeExact(16L);
    assertThat(FFMUtil.isNull(memory)).isFalse();

    // WHEN-THEN
    assertThatCode(() -> FFMUtil.free(memory)).doesNotThrowAnyException();
  }

  @Test
  void free_acceptsNullAddress() {
    // like free(NULL) in C
    assertThatCode(() -> FFMUtil.free(MemorySegment.NULL)).doesNotThrowAnyException();
  }
}

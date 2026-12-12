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

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.foreign.Arena;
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
}

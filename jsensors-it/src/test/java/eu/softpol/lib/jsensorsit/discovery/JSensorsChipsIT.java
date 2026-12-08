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
package eu.softpol.lib.jsensorsit.discovery;

import static org.assertj.core.api.Assertions.assertThat;

import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensorsit.support.annotation.Libsensors5IT;
import org.junit.jupiter.api.Test;

public class JSensorsChipsIT {

  // the containers see the hwmon devices of the host, the list may be empty
  @Libsensors5IT
  @Test
  void should_chips_be_consistent() {
    var chips = JSensors.getInstance().chips();
    System.out.println("Detected chips: " + chips);

    assertThat(chips).isSameAs(JSensors.getInstance().chips());
    assertThat(chips).allSatisfy(chip -> {
      assertThat(chip.name()).isNotBlank();
      assertThat(chip.features()).allSatisfy(feature -> {
        assertThat(feature.label()).isNotBlank();
        assertThat(feature.subfeatures()).allSatisfy(subfeature ->
            assertThat(subfeature.name()).startsWith(feature.name() + "_"));
      });
    });
  }
}

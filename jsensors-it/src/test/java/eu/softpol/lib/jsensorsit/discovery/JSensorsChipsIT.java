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

import eu.softpol.lib.jsensors.Chip;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;
import eu.softpol.lib.jsensorsit.Defs;
import eu.softpol.lib.jsensorsit.support.TestChip;
import eu.softpol.lib.jsensorsit.support.TestFeature;
import eu.softpol.lib.jsensorsit.support.annotation.Libsensors5IT;
import org.junit.jupiter.api.Test;

public class JSensorsChipsIT {

  @Libsensors5IT
  @Test
  void should_chips_match_the_board() {
    var chips = JSensors.getInstance().chips();

    assertThat(chips).isSameAs(JSensors.getInstance().chips());
    assertThat(chips.stream().map(JSensorsChipsIT::toTestChip).toList())
        .containsExactlyInAnyOrderElementsOf(Defs.CHIPS);
  }

  @Libsensors5IT
  @Test
  void should_read_temperatures() {
    var chips = JSensors.getInstance().chips();

    assertThat(chips).hasSameSizeAs(Defs.CHIPS);
    assertThat(chips).allSatisfy(chip -> {
      var input = chip.features().getFirst().subfeature(SubfeatureType.TEMP_INPUT).orElseThrow();
      double value = input.read();
      System.out.println(chip.name() + " " + input.name() + " = " + value);
      assertThat(value).isBetween(Defs.MIN_TEMPERATURE, Defs.MAX_TEMPERATURE);
    });
  }

  private static TestChip toTestChip(Chip chip) {
    return new TestChip(
        chip.name(),
        chip.adapter(),
        chip.features().stream()
            .map(feature -> new TestFeature(
                feature.name(),
                feature.label(),
                feature.type(),
                feature.subfeatures().stream().map(Subfeature::name).toList()))
            .toList());
  }
}

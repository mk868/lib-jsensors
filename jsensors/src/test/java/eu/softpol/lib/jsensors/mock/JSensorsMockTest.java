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
package eu.softpol.lib.jsensors.mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import eu.softpol.lib.jsensors.Chip;
import eu.softpol.lib.jsensors.Feature;
import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;
import org.junit.jupiter.api.Test;

class JSensorsMockTest {

  private static JSensorsMock twoChips() {
    return JSensorsMock.builder()
        .chip("coretemp-isa-0000", c -> c
            .adapter("ISA adapter")
            .feature("temp1", FeatureType.TEMP, f -> f
                .label("Package id 0")
                .subfeature("temp1_input", SubfeatureType.TEMP_INPUT, 45.0)
                .subfeature("temp1_crit", SubfeatureType.TEMP_CRIT, s -> s
                    .value(100.0)
                    .readable(false)
                    .writable(true))))
        .chip("acpitz-virtual-0", c -> c
            .feature("temp1", FeatureType.TEMP, f -> f
                .subfeature("temp1_input", SubfeatureType.TEMP_INPUT, 30.0)))
        .build();
  }

  private static Subfeature subfeature(JSensorsMock mock, String chip, String feature,
      SubfeatureType type) {
    return mock.jsensors().chip(chip).flatMap(c -> c.feature(feature))
        .flatMap(f -> f.subfeature(type)).orElseThrow();
  }

  @Test
  void build_createsModel() {
    // WHEN
    var jsensors = twoChips().jsensors();

    // THEN
    assertThat(jsensors.version()).isEqualTo("mock");
    assertThat(jsensors.chips()).extracting(Chip::name, Chip::adapter).containsExactly(
        tuple("coretemp-isa-0000", "ISA adapter"),
        tuple("acpitz-virtual-0", null));
    var coretemp = jsensors.chips().get(0);
    assertThat(coretemp.features()).singleElement()
        .extracting(Feature::name, Feature::label, Feature::type)
        .containsExactly("temp1", "Package id 0", FeatureType.TEMP);
    assertThat(coretemp.features().get(0).subfeatures())
        .extracting(Subfeature::name, Subfeature::type, Subfeature::readable, Subfeature::writable)
        .containsExactly(
            tuple("temp1_input", SubfeatureType.TEMP_INPUT, true, false),
            tuple("temp1_crit", SubfeatureType.TEMP_CRIT, false, true));
  }

  @Test
  void version_setByBuilder() {
    // GIVEN
    var jsensors = JSensorsMock.builder().version("3.6.0").build().jsensors();

    // WHEN-THEN
    assertThat(jsensors.version()).isEqualTo("3.6.0");
  }

  @Test
  void label_defaultsToFeatureName() {
    var feature = twoChips().jsensors().chip("acpitz-virtual-0").orElseThrow().features().get(0);

    assertThat(feature.label()).isEqualTo("temp1");
  }

  @Test
  void read_returnsValue_changedByProbe() {
    // GIVEN
    var mock = twoChips();
    var input = subfeature(mock, "coretemp-isa-0000", "temp1", SubfeatureType.TEMP_INPUT);
    assertThat(input.read()).isEqualTo(45.0);

    // WHEN
    mock.subfeature("coretemp-isa-0000", "temp1_input").setValue(95.0);

    // THEN
    assertThat(input.read()).isEqualTo(95.0);
    // the same name on another chip is a separate subfeature
    assertThat(subfeature(mock, "acpitz-virtual-0", "temp1", SubfeatureType.TEMP_INPUT).read())
        .isEqualTo(30.0);
  }

  @Test
  void read_usesCallback_untilCleared() {
    // GIVEN
    var mock = twoChips();
    var probe = mock.subfeature("coretemp-isa-0000", "temp1_input");
    var input = subfeature(mock, "coretemp-isa-0000", "temp1", SubfeatureType.TEMP_INPUT);

    // WHEN-THEN
    probe.setReadCallback(() -> 70.0);
    assertThat(input.read()).isEqualTo(70.0);
    probe.clearReadCallback();
    assertThat(input.read()).isEqualTo(45.0);
  }

  @Test
  void read_usesCallbackFromBuilder() {
    var mock = JSensorsMock.builder()
        .chip("nct6775-isa-0290", c -> c
            .feature("fan1", FeatureType.FAN, f -> f
                .subfeature("fan1_input", SubfeatureType.FAN_INPUT,
                    s -> s.readCallback(() -> 1200.0))))
        .build();

    assertThat(subfeature(mock, "nct6775-isa-0290", "fan1", SubfeatureType.FAN_INPUT).read())
        .isEqualTo(1200.0);
  }

  @Test
  void read_propagatesCallbackException() {
    // GIVEN
    var mock = twoChips();
    mock.subfeature("coretemp-isa-0000", "temp1_input").setReadCallback(() -> {
      throw new JSensorsException("simulated failure");
    });
    var input = subfeature(mock, "coretemp-isa-0000", "temp1", SubfeatureType.TEMP_INPUT);

    // WHEN-THEN
    assertThatThrownBy(input::read)
        .isInstanceOf(JSensorsException.class)
        .hasMessage("simulated failure");
  }

  @Test
  void read_notReadable_throws() {
    var crit = subfeature(twoChips(), "coretemp-isa-0000", "temp1", SubfeatureType.TEMP_CRIT);

    assertThatThrownBy(crit::read)
        .isInstanceOf(JSensorsException.class)
        .hasMessage("Cannot read temp1_crit: Can't read");
  }

  @Test
  void subfeature_unknownChip_throws() {
    assertThatThrownBy(() -> twoChips().subfeature("coretemp", "temp1_input"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Chip 'coretemp' not found");
  }

  @Test
  void subfeature_unknownSubfeature_throws() {
    assertThatThrownBy(() -> twoChips().subfeature("acpitz-virtual-0", "temp1_crit"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Subfeature 'temp1_crit' not found in chip 'acpitz-virtual-0'");
  }

  @Test
  void duplicateChip_throws() {
    var builder = JSensorsMock.builder().chip("acpitz-virtual-0", c -> {
    });

    assertThatThrownBy(() -> builder.chip("acpitz-virtual-0", c -> {
    }))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Duplicate chip 'acpitz-virtual-0'");
  }

  @Test
  void duplicateFeature_throws() {
    assertThatThrownBy(() -> JSensorsMock.builder().chip("acpitz-virtual-0", c -> c
        .feature("temp1", FeatureType.TEMP, f -> {
        })
        .feature("temp1", FeatureType.TEMP, f -> {
        })))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Duplicate feature 'temp1' in chip 'acpitz-virtual-0'");
  }

  @Test
  void duplicateSubfeature_acrossFeatures_throws() {
    assertThatThrownBy(() -> JSensorsMock.builder().chip("acpitz-virtual-0", c -> c
        .feature("temp1", FeatureType.TEMP, f -> f
            .subfeature("temp1_input", SubfeatureType.TEMP_INPUT))
        .feature("temp2", FeatureType.TEMP, f -> f
            .subfeature("temp1_input", SubfeatureType.TEMP_INPUT))))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Duplicate subfeature 'temp1_input' in chip 'acpitz-virtual-0'");
  }
}

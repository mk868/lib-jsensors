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
package eu.softpol.lib.jsensors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LookupTest {

  record TestFeature(String name, String label, FeatureType type, List<Subfeature> subfeatures)
      implements Feature {

  }

  record TestSubfeature(String name, SubfeatureType type) implements Subfeature {

    @Override
    public boolean readable() {
      return true;
    }

    @Override
    public boolean writable() {
      return false;
    }

    @Override
    public double read() {
      return 0;
    }
  }

  record TestChip(String name, @Nullable String adapter, List<Feature> features)
      implements Chip {

  }

  record TestJSensors(String version, List<Chip> chips) implements JSensors {

  }

  private static final Subfeature TEMP1_INPUT =
      new TestSubfeature("temp1_input", SubfeatureType.TEMP_INPUT);
  private static final Subfeature TEMP1_CRIT =
      new TestSubfeature("temp1_crit", SubfeatureType.TEMP_CRIT);
  /// never produced by libsensors, only to check which match wins
  private static final Subfeature TEMP1_CRIT_DUPLICATE =
      new TestSubfeature("temp1_crit2", SubfeatureType.TEMP_CRIT);
  private static final Feature TEMP1 = new TestFeature("temp1", "Package id 0", FeatureType.TEMP,
      List.of(TEMP1_INPUT, TEMP1_CRIT, TEMP1_CRIT_DUPLICATE));
  private static final Feature TEMP2 = new TestFeature("temp2", "Core 0", FeatureType.TEMP,
      List.of());
  /// the same label as TEMP2, e.g. from a sensors.conf `label` statement
  private static final Feature TEMP3 = new TestFeature("temp3", "Core 0", FeatureType.TEMP,
      List.of());
  private static final Chip CORETEMP = new TestChip("coretemp-isa-0000", "ISA adapter",
      List.of(TEMP1, TEMP2, TEMP3));
  private static final Chip NVME = new TestChip("nvme-pci-0100", "PCI adapter", List.of());
  private static final JSensors JSENSORS = new TestJSensors("3.6.0", List.of(CORETEMP, NVME));

  @Test
  void chip_findsByName() {
    assertThat(JSENSORS.chip("nvme-pci-0100")).containsSame(NVME);
  }

  @Test
  void chip_emptyWhenNotFound() {
    assertThat(JSENSORS.chip("coretemp")).isEmpty(); // a prefix is not a name
  }

  @Test
  void feature_findsByName() {
    assertThat(CORETEMP.feature("temp2")).containsSame(TEMP2);
  }

  @Test
  void feature_emptyWhenNotFound() {
    assertThat(CORETEMP.feature("Core 0")).isEmpty(); // a label is not a name
  }

  @Test
  void featureByLabel_findsByLabel() {
    assertThat(CORETEMP.featureByLabel("Package id 0")).containsSame(TEMP1);
  }

  @Test
  void featureByLabel_emptyWhenNotFound() {
    assertThat(CORETEMP.featureByLabel("temp1")).isEmpty(); // a name is not a label
  }

  @Test
  void featureByLabel_returnsFirstMatch() {
    assertThat(CORETEMP.featureByLabel("Core 0")).containsSame(TEMP2);
  }

  @Test
  void subfeature_findsByType() {
    assertThat(TEMP1.subfeature(SubfeatureType.TEMP_INPUT)).containsSame(TEMP1_INPUT);
  }

  @Test
  void subfeature_emptyWhenNotFound() {
    assertThat(TEMP1.subfeature(SubfeatureType.TEMP_MAX)).isEmpty();
  }

  @Test
  void subfeature_returnsFirstMatch() {
    assertThat(TEMP1.subfeature(SubfeatureType.TEMP_CRIT)).containsSame(TEMP1_CRIT);
  }

  /// the main value chosen by `print_chip_*` in lm-sensors `prog/sensors/chips.c`
  @ParameterizedTest
  @CsvSource({
      "IN, IN_INPUT",
      "FAN, FAN_INPUT",
      "TEMP, TEMP_INPUT",
      "POWER, POWER_INPUT",
      "ENERGY, ENERGY_INPUT",
      "CURR, CURR_INPUT",
      "HUMIDITY, HUMIDITY_INPUT",
      "PWM, PWM_IO",
      "FREQ, FREQ_INPUT",
      "VID, VID",
      "INTRUSION, INTRUSION_ALARM",
      "BEEP_ENABLE, BEEP_ENABLE"
  })
  void input_findsMainValueOfType(FeatureType type, SubfeatureType inputType) {
    // GIVEN: a limit listed before the input
    var input = new TestSubfeature("x1_input", inputType);
    var feature = new TestFeature("x1", "x1", type,
        List.of(new TestSubfeature("x1_beep", SubfeatureType.TEMP_BEEP), input));

    // WHEN-THEN
    assertThat(feature.input()).containsSame(input);
  }

  @Test
  void input_power_fallsBackToAverage() {
    var average = new TestSubfeature("power1_average", SubfeatureType.POWER_AVERAGE);
    var feature = new TestFeature("power1", "power1", FeatureType.POWER, List.of(average));

    assertThat(feature.input()).containsSame(average);
  }

  @Test
  void input_power_prefersInstantaneous() {
    var input = new TestSubfeature("power1_input", SubfeatureType.POWER_INPUT);
    var feature = new TestFeature("power1", "power1", FeatureType.POWER, List.of(
        new TestSubfeature("power1_average", SubfeatureType.POWER_AVERAGE), input));

    assertThat(feature.input()).containsSame(input);
  }

  @Test
  void input_emptyWhenMissing() {
    var feature = new TestFeature("temp1", "temp1", FeatureType.TEMP,
        List.of(new TestSubfeature("temp1_fault", SubfeatureType.TEMP_FAULT)));

    assertThat(feature.input()).isEmpty();
  }

  @Test
  void input_emptyForUnknownType() {
    var feature = new TestFeature("foo1", "foo1", FeatureType.UNKNOWN,
        List.of(new TestSubfeature("foo1_input", SubfeatureType.UNKNOWN)));

    assertThat(feature.input()).isEmpty();
  }

  @Test
  @SuppressWarnings("NullAway")
  void chip_throwWhenNameIsNull() {
    assertThatThrownBy(() -> JSENSORS.chip(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("Argument 'name' must not be null");
  }

  @Test
  @SuppressWarnings("NullAway")
  void feature_throwWhenNameIsNull() {
    assertThatThrownBy(() -> CORETEMP.feature(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("Argument 'name' must not be null");
  }

  @Test
  @SuppressWarnings("NullAway")
  void featureByLabel_throwWhenLabelIsNull() {
    assertThatThrownBy(() -> CORETEMP.featureByLabel(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("Argument 'label' must not be null");
  }

  @Test
  @SuppressWarnings("NullAway")
  void subfeature_throwWhenTypeIsNull() {
    assertThatThrownBy(() -> TEMP1.subfeature(null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("Argument 'type' must not be null");
  }
}

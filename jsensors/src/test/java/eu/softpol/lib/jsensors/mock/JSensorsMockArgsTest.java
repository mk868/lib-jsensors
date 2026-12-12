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

import static eu.softpol.lib.jsensors.FeatureType.TEMP;
import static eu.softpol.lib.jsensors.SubfeatureType.TEMP_INPUT;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import eu.softpol.lib.jsensors.mock.JSensorsMock.SubfeatureBuilder;
import java.util.List;
import java.util.function.Consumer;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.FieldSource;

/// Every argument of the mock API is checked for `null` before it is used
@SuppressWarnings("NullAway")
class JSensorsMockArgsTest {

  private static JSensorsMock mock() {
    return JSensorsMock.builder()
        .chip("acpitz-virtual-0", c -> c
            .feature("temp1", TEMP, f -> f
                .subfeature("temp1_input", TEMP_INPUT, 30.0)))
        .build();
  }

  private static Arguments nullArgument(String method, String argName, ThrowingCallable call) {
    return arguments(named(method, call), argName);
  }

  static final List<Arguments> NULL_ARGUMENTS = List.of(
      nullArgument("Builder.chip", "name",
          () -> JSensorsMock.builder().chip(null, c -> {
          })),
      nullArgument("Builder.chip", "chipBuilder",
          () -> JSensorsMock.builder().chip("acpitz-virtual-0", null)),
      nullArgument("Builder.version", "version",
          () -> JSensorsMock.builder().version(null)),
      nullArgument("ChipBuilder.adapter", "adapter",
          () -> JSensorsMock.builder().chip("acpitz-virtual-0", c -> c.adapter(null))),
      nullArgument("ChipBuilder.feature", "name",
          () -> JSensorsMock.builder().chip("acpitz-virtual-0", c -> c.feature(null, TEMP, f -> {
          }))),
      nullArgument("ChipBuilder.feature", "type",
          () -> JSensorsMock.builder().chip("acpitz-virtual-0", c -> c.feature("temp1", null, f -> {
          }))),
      nullArgument("ChipBuilder.feature", "featureBuilder",
          () -> JSensorsMock.builder()
              .chip("acpitz-virtual-0", c -> c.feature("temp1", TEMP, null))),
      nullArgument("FeatureBuilder.label", "label",
          () -> feature(f -> f.label(null))),
      nullArgument("FeatureBuilder.subfeature(name, type)", "name",
          () -> feature(f -> f.subfeature(null, TEMP_INPUT))),
      nullArgument("FeatureBuilder.subfeature(name, type)", "type",
          () -> feature(f -> f.subfeature("temp1_input", null))),
      nullArgument("FeatureBuilder.subfeature(name, type, value)", "name",
          () -> feature(f -> f.subfeature(null, TEMP_INPUT, 30.0))),
      nullArgument("FeatureBuilder.subfeature(name, type, value)", "type",
          () -> feature(f -> f.subfeature("temp1_input", null, 30.0))),
      nullArgument("FeatureBuilder.subfeature(name, type, subfeatureBuilder)", "name",
          () -> feature(f -> f.subfeature(null, TEMP_INPUT, s -> {
          }))),
      nullArgument("FeatureBuilder.subfeature(name, type, subfeatureBuilder)", "type",
          () -> feature(f -> f.subfeature("temp1_input", null, s -> {
          }))),
      nullArgument("FeatureBuilder.subfeature(name, type, subfeatureBuilder)", "subfeatureBuilder",
          () -> feature(f -> f.subfeature("temp1_input", TEMP_INPUT, null))),
      nullArgument("SubfeatureBuilder.readCallback", "callback",
          () -> feature(f -> f.subfeature("temp1_input", TEMP_INPUT, s -> s.readCallback(null)))),
      nullArgument("JSensorsMock.subfeature", "chipName",
          () -> mock().subfeature(null, "temp1_input")),
      nullArgument("JSensorsMock.subfeature", "subfeatureName",
          () -> mock().subfeature("acpitz-virtual-0", null)),
      nullArgument("SubfeatureProbe.setReadCallback", "callback",
          () -> mock().subfeature("acpitz-virtual-0", "temp1_input").setReadCallback(null))
  );

  private static void feature(Consumer<JSensorsMock.FeatureBuilder> featureBuilder) {
    JSensorsMock.builder()
        .chip("acpitz-virtual-0", c -> c.feature("temp1", TEMP, featureBuilder));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @FieldSource("NULL_ARGUMENTS")
  void throwWhenArgumentIsNull(ThrowingCallable call, String argName) {
    assertThatThrownBy(call)
        .isInstanceOf(NullPointerException.class)
        .hasMessage("Argument '%s' must not be null", argName);
  }
}

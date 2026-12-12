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

import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.SubfeatureType;
import eu.softpol.lib.jsensors.internal.mock.JSensorsMockBuilderImpl;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

/// Entry point of the mock: builds the mocked sensors and gives access to them through probes.
///
/// Pass [#jsensors()] to the code under test. Use [#subfeature(String, String)] in the test to
/// change the values it reads. No native library is loaded, so the mock works on any platform.
///
/// ```java
/// var mock = JSensorsMock.builder()
///     .chip("coretemp-isa-0000", c -> c
///         .adapter("ISA adapter")
///         .feature("temp1", FeatureType.TEMP, f -> f
///             .label("Package id 0")
///             .subfeature("temp1_input", SubfeatureType.TEMP_INPUT, 45.0)))
///     .build();
///
/// var monitor = new CpuMonitor(mock.jsensors());
/// mock.subfeature("coretemp-isa-0000", "temp1_input").setValue(95.0);
/// ```
public interface JSensorsMock {

  /// Returns the mocked [JSensors] API, which behaves like the real backend.
  ///
  /// @return the mocked API, the same instance on every call
  JSensors jsensors();

  /// Returns the probe of a subfeature, subfeature names are unique within a chip.
  ///
  /// @param chipName       the chip name, e.g. `coretemp-isa-0000`
  /// @param subfeatureName the subfeature name, e.g. `temp1_input`
  /// @return the probe
  /// @throws IllegalArgumentException if no such chip or subfeature was configured
  SubfeatureProbe subfeature(String chipName, String subfeatureName);

  /// Creates a builder of an empty mock, without chips.
  ///
  /// @return a new builder
  static Builder builder() {
    return new JSensorsMockBuilderImpl();
  }

  /// Builder of the [JSensorsMock], chips are listed in the order they are added
  interface Builder {

    /// Adds a chip.
    ///
    /// @param name        the chip name, e.g. `coretemp-isa-0000`
    /// @param chipBuilder configures the chip
    /// @return this builder
    /// @throws IllegalArgumentException if a chip with this name already exists, or the chip has
    ///                                  duplicate feature or subfeature names
    Builder chip(String name, Consumer<ChipBuilder> chipBuilder);

    /// Sets the value returned by [JSensors#version()], `"mock"` by default.
    ///
    /// @param version the libsensors version to report, e.g. `3.6.0`
    /// @return this builder
    Builder version(String version);

    /// Builds the mock.
    ///
    /// @return the mock
    JSensorsMock build();
  }

  /// Configures a [eu.softpol.lib.jsensors.Chip], features are listed in the order they are added
  interface ChipBuilder {

    /// Sets the bus adapter name, `null` by default.
    ///
    /// @param adapter the adapter name, e.g. `ISA adapter`
    /// @return this builder
    ChipBuilder adapter(String adapter);

    /// Adds a feature.
    ///
    /// @param name           the feature name, e.g. `temp1`
    /// @param type           the feature type
    /// @param featureBuilder configures the feature
    /// @return this builder
    /// @throws IllegalArgumentException if the chip already has a feature with this name
    ChipBuilder feature(String name, FeatureType type, Consumer<FeatureBuilder> featureBuilder);
  }

  /// Configures a [eu.softpol.lib.jsensors.Feature], subfeatures are listed in the order they are
  /// added
  interface FeatureBuilder {

    /// Sets the label, the feature name by default, as in libsensors.
    ///
    /// @param label the label, e.g. `Package id 0`
    /// @return this builder
    FeatureBuilder label(String label);

    /// Adds a readable, not writable subfeature with the value `0.0`.
    ///
    /// @param name the subfeature name, e.g. `temp1_alarm`
    /// @param type the subfeature type
    /// @return this builder
    /// @throws IllegalArgumentException if the chip already has a subfeature with this name
    FeatureBuilder subfeature(String name, SubfeatureType type);

    /// Adds a readable, not writable subfeature with the given value.
    ///
    /// @param name  the subfeature name, e.g. `temp1_input`
    /// @param type  the subfeature type
    /// @param value the initial value, in the libsensors units, e.g. °C
    /// @return this builder
    /// @throws IllegalArgumentException if the chip already has a subfeature with this name
    FeatureBuilder subfeature(String name, SubfeatureType type, double value);

    /// Adds a subfeature with full configuration.
    ///
    /// @param name              the subfeature name, e.g. `temp1_crit`
    /// @param type              the subfeature type
    /// @param subfeatureBuilder configures the subfeature
    /// @return this builder
    /// @throws IllegalArgumentException if the chip already has a subfeature with this name
    FeatureBuilder subfeature(String name, SubfeatureType type,
        Consumer<SubfeatureBuilder> subfeatureBuilder);
  }

  /// Configures a [eu.softpol.lib.jsensors.Subfeature]
  interface SubfeatureBuilder {

    /// Sets whether the subfeature is readable, `true` by default.
    ///
    /// Reading a not readable subfeature throws [eu.softpol.lib.jsensors.JSensorsException], as
    /// the real backend does.
    ///
    /// @param readable `false` to make reads fail
    /// @return this builder
    SubfeatureBuilder readable(boolean readable);

    /// Sets whether the subfeature is writable, `false` by default.
    ///
    /// Only reported by [eu.softpol.lib.jsensors.Subfeature#writable()], JSensors cannot write
    /// values yet.
    ///
    /// @param writable `true` to report the subfeature as writable
    /// @return this builder
    SubfeatureBuilder writable(boolean writable);

    /// Sets the initial value, `0.0` by default.
    ///
    /// @param value the value, in the libsensors units, e.g. °C
    /// @return this builder
    SubfeatureBuilder value(double value);

    /// Sets the initial read callback, see [SubfeatureProbe#setReadCallback(DoubleSupplier)].
    ///
    /// @param callback computes the value on every read
    /// @return this builder
    SubfeatureBuilder readCallback(DoubleSupplier callback);
  }
}

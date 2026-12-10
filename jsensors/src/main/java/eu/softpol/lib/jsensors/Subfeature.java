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

/// A single value of a {@link Feature}, e.g. `temp1_input` or `temp1_crit`
public interface Subfeature {

  /// The subfeature name, e.g. `temp1_input`
  ///
  /// @return the name
  String name();

  /// The subfeature type
  ///
  /// @return the type
  SubfeatureType type();

  /// Whether the value can be read
  ///
  /// @return `true` if readable
  boolean readable();

  /// Whether the value can be written
  ///
  /// @return `true` if writable
  boolean writable();

  /// Reads the current value, with the configuration's `compute` rules applied.
  ///
  /// @return the value in the libsensors units: °C, V, A, W, J, RPM, % (humidity)
  /// @throws JSensorsException if the value cannot be read, e.g. the subfeature is not readable or
  ///                           its chip is no longer present
  double read();
}

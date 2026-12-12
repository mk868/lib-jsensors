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

import static eu.softpol.lib.jsensors.internal.ArgCheck.checkNonNull;

import eu.softpol.lib.jsensors.internal.libsensors5.Libsensors5JSensors;
import java.util.List;
import java.util.Optional;

/// Entry point for the JSensors library
///
/// @see JSensors#getInstance() for the default JSensors implementation
public interface JSensors {

  /// Retrieves the version of the libsensors library.
  ///
  /// @return a string representing the version, for example `3.6.0`
  String version();

  /// Retrieves the chips detected by libsensors.
  ///
  /// The list is read once, when the library is initialized, chips added later are not visible
  /// until the JVM restarts.
  ///
  /// @return the detected chips, empty if there are none
  List<Chip> chips();

  /// Find chip by its name
  ///
  /// @param name the chip name as printed by the `sensors` command, e.g. `coretemp-isa-0000`
  /// @return the chip, empty if no chip with this name has been detected
  default Optional<Chip> chip(String name) {
    checkNonNull(name, "name");
    return chips().stream().filter(c -> c.name().equals(name)).findFirst();
  }

  /// Provides the default implementation of the {@link JSensors} interface.
  ///
  /// libsensors keeps its state per process, so every call returns the same instance. The library
  /// is initialized with the default configuration on the first call and stays initialized until
  /// the JVM exits.
  ///
  /// @return the {@link JSensors} instance
  /// @throws JSensorsException if the libsensors library cannot be opened or initialized
  static JSensors getInstance() {
    return Libsensors5JSensors.getInstance();
  }
}

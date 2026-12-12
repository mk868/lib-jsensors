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

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/// A chip detected by libsensors, e.g. a temperature sensor of the CPU
public interface Chip {

  /// The chip name as printed by the `sensors` command
  ///
  /// @return the name, e.g. `coretemp-isa-0000`
  String name();

  /// The name of the bus adapter
  ///
  /// @return the adapter name, e.g. `ISA adapter`, `null` if unknown
  @Nullable String adapter();

  /// The features of the chip
  ///
  /// @return the features
  List<Feature> features();

  /// Find feature by its name
  ///
  /// @param name the feature name, e.g. `temp1`
  /// @return the feature, empty if the chip has none with this name
  default Optional<Feature> feature(String name) {
    checkNonNull(name, "name");
    return features().stream().filter(f -> f.name().equals(name)).findFirst();
  }

  /// Find feature by its label
  ///
  /// Useful when feature numbers vary between machines, e.g. the coretemp core temperatures are
  /// numbered by the internal core IDs, which may skip.
  ///
  /// @param label the label to look for, e.g. `Core 0`
  /// @return the first feature with the given label, empty if the chip has none
  default Optional<Feature> featureByLabel(String label) {
    checkNonNull(label, "label");
    return features().stream().filter(f -> f.label().equals(label)).findFirst();
  }
}

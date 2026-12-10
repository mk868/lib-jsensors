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

import java.util.List;
import java.util.Optional;

/// A single measured quantity of a {@link Chip}, e.g. `temp1`
///
/// @param name        the feature name, e.g. `temp1`
/// @param label       the label from the configuration or the driver, e.g. `Package id 0`, the
///                    name if there is none
/// @param type        the feature type
/// @param subfeatures the values of the feature, e.g. the input and the critical limit
public record Feature(String name, String label, FeatureType type, List<Subfeature> subfeatures) {

  public Feature {
    subfeatures = List.copyOf(subfeatures);
  }

  /// Find subfeature by its type
  ///
  /// @param type the subfeature type to look for
  /// @return the first subfeature of the given type, empty if the feature has none
  public Optional<Subfeature> subfeature(SubfeatureType type) {
    return subfeatures.stream().filter(s -> s.type() == type).findFirst();
  }
}

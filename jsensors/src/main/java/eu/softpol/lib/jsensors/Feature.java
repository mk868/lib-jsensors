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

/// A single measured quantity of a {@link Chip}, e.g. `temp1`
public interface Feature {

  /// The feature name
  ///
  /// @return the name, e.g. `temp1`
  String name();

  /// The label from the configuration or the driver
  ///
  /// @return the label, e.g. `Package id 0`, the name if there is none
  String label();

  /// The feature type
  ///
  /// @return the type
  FeatureType type();

  /// The values of the feature, e.g. the input and the critical limit
  ///
  /// @return the subfeatures
  List<Subfeature> subfeatures();

  /// Find subfeature by its type
  ///
  /// @param type the subfeature type to look for
  /// @return the first subfeature of the given type, empty if the feature has none
  default Optional<Subfeature> subfeature(SubfeatureType type) {
    checkNonNull(type, "type");
    return subfeatures().stream().filter(s -> s.type() == type).findFirst();
  }

  /// Find the main value of the feature, the one printed by the `sensors` command
  ///
  /// E.g. [SubfeatureType#TEMP_INPUT] of a [FeatureType#TEMP] feature. A [FeatureType#POWER]
  /// feature reports the instantaneous power, or the average power if the driver provides only
  /// that. Temperatures and fans may also report a sensor fault, see [SubfeatureType#TEMP_FAULT]
  /// and [SubfeatureType#FAN_FAULT].
  ///
  /// @return the main subfeature, empty if the feature has none or its type is unknown
  default Optional<Subfeature> input() {
    return switch (type()) {
      case IN -> subfeature(SubfeatureType.IN_INPUT);
      case FAN -> subfeature(SubfeatureType.FAN_INPUT);
      case TEMP -> subfeature(SubfeatureType.TEMP_INPUT);
      case POWER -> subfeature(SubfeatureType.POWER_INPUT)
          .or(() -> subfeature(SubfeatureType.POWER_AVERAGE));
      case ENERGY -> subfeature(SubfeatureType.ENERGY_INPUT);
      case CURR -> subfeature(SubfeatureType.CURR_INPUT);
      case HUMIDITY -> subfeature(SubfeatureType.HUMIDITY_INPUT);
      case PWM -> subfeature(SubfeatureType.PWM_IO);
      case VID -> subfeature(SubfeatureType.VID);
      case INTRUSION -> subfeature(SubfeatureType.INTRUSION_ALARM);
      case BEEP_ENABLE -> subfeature(SubfeatureType.BEEP_ENABLE);
      case FREQ -> subfeature(SubfeatureType.FREQ_INPUT);
      case UNKNOWN -> Optional.empty();
    };
  }
}

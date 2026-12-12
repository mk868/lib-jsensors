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
package eu.softpol.lib.jsensors.internal.libsensors5;

import static eu.softpol.lib.jsensors.internal.ffm.libsensors5.libsensors_h.*;
import static java.util.Map.entry;

import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.SubfeatureType;
import java.util.Map;

/// Maps the libsensors type codes, unknown codes map to `UNKNOWN`
final class Libsensors5Types {

  private static final Map<Integer, FeatureType> FEATURE_TYPES = Map.ofEntries(
      entry(SENSORS_FEATURE_IN(), FeatureType.IN),
      entry(SENSORS_FEATURE_FAN(), FeatureType.FAN),
      entry(SENSORS_FEATURE_TEMP(), FeatureType.TEMP),
      entry(SENSORS_FEATURE_POWER(), FeatureType.POWER),
      entry(SENSORS_FEATURE_ENERGY(), FeatureType.ENERGY),
      entry(SENSORS_FEATURE_CURR(), FeatureType.CURR),
      entry(SENSORS_FEATURE_HUMIDITY(), FeatureType.HUMIDITY),
      entry(SENSORS_FEATURE_PWM(), FeatureType.PWM),
      entry(SENSORS_FEATURE_VID(), FeatureType.VID),
      entry(SENSORS_FEATURE_INTRUSION(), FeatureType.INTRUSION),
      entry(SENSORS_FEATURE_BEEP_ENABLE(), FeatureType.BEEP_ENABLE),
      entry(SENSORS_FEATURE_FREQ(), FeatureType.FREQ),
      entry(SENSORS_FEATURE_UNKNOWN(), FeatureType.UNKNOWN)
  );

  private static final Map<Integer, SubfeatureType> SUBFEATURE_TYPES = Map.ofEntries(
      entry(SENSORS_SUBFEATURE_IN_INPUT(), SubfeatureType.IN_INPUT),
      entry(SENSORS_SUBFEATURE_IN_MIN(), SubfeatureType.IN_MIN),
      entry(SENSORS_SUBFEATURE_IN_MAX(), SubfeatureType.IN_MAX),
      entry(SENSORS_SUBFEATURE_IN_LCRIT(), SubfeatureType.IN_LCRIT),
      entry(SENSORS_SUBFEATURE_IN_CRIT(), SubfeatureType.IN_CRIT),
      entry(SENSORS_SUBFEATURE_IN_AVERAGE(), SubfeatureType.IN_AVERAGE),
      entry(SENSORS_SUBFEATURE_IN_LOWEST(), SubfeatureType.IN_LOWEST),
      entry(SENSORS_SUBFEATURE_IN_HIGHEST(), SubfeatureType.IN_HIGHEST),
      entry(SENSORS_SUBFEATURE_IN_RATED_MIN(), SubfeatureType.IN_RATED_MIN),
      entry(SENSORS_SUBFEATURE_IN_RATED_MAX(), SubfeatureType.IN_RATED_MAX),
      entry(SENSORS_SUBFEATURE_IN_ALARM(), SubfeatureType.IN_ALARM),
      entry(SENSORS_SUBFEATURE_IN_MIN_ALARM(), SubfeatureType.IN_MIN_ALARM),
      entry(SENSORS_SUBFEATURE_IN_MAX_ALARM(), SubfeatureType.IN_MAX_ALARM),
      entry(SENSORS_SUBFEATURE_IN_BEEP(), SubfeatureType.IN_BEEP),
      entry(SENSORS_SUBFEATURE_IN_LCRIT_ALARM(), SubfeatureType.IN_LCRIT_ALARM),
      entry(SENSORS_SUBFEATURE_IN_CRIT_ALARM(), SubfeatureType.IN_CRIT_ALARM),
      entry(SENSORS_SUBFEATURE_FAN_INPUT(), SubfeatureType.FAN_INPUT),
      entry(SENSORS_SUBFEATURE_FAN_MIN(), SubfeatureType.FAN_MIN),
      entry(SENSORS_SUBFEATURE_FAN_MAX(), SubfeatureType.FAN_MAX),
      entry(SENSORS_SUBFEATURE_FAN_ALARM(), SubfeatureType.FAN_ALARM),
      entry(SENSORS_SUBFEATURE_FAN_FAULT(), SubfeatureType.FAN_FAULT),
      entry(SENSORS_SUBFEATURE_FAN_DIV(), SubfeatureType.FAN_DIV),
      entry(SENSORS_SUBFEATURE_FAN_BEEP(), SubfeatureType.FAN_BEEP),
      entry(SENSORS_SUBFEATURE_FAN_PULSES(), SubfeatureType.FAN_PULSES),
      entry(SENSORS_SUBFEATURE_FAN_MIN_ALARM(), SubfeatureType.FAN_MIN_ALARM),
      entry(SENSORS_SUBFEATURE_FAN_MAX_ALARM(), SubfeatureType.FAN_MAX_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_INPUT(), SubfeatureType.TEMP_INPUT),
      entry(SENSORS_SUBFEATURE_TEMP_MAX(), SubfeatureType.TEMP_MAX),
      entry(SENSORS_SUBFEATURE_TEMP_MAX_HYST(), SubfeatureType.TEMP_MAX_HYST),
      entry(SENSORS_SUBFEATURE_TEMP_MIN(), SubfeatureType.TEMP_MIN),
      entry(SENSORS_SUBFEATURE_TEMP_CRIT(), SubfeatureType.TEMP_CRIT),
      entry(SENSORS_SUBFEATURE_TEMP_CRIT_HYST(), SubfeatureType.TEMP_CRIT_HYST),
      entry(SENSORS_SUBFEATURE_TEMP_LCRIT(), SubfeatureType.TEMP_LCRIT),
      entry(SENSORS_SUBFEATURE_TEMP_EMERGENCY(), SubfeatureType.TEMP_EMERGENCY),
      entry(SENSORS_SUBFEATURE_TEMP_EMERGENCY_HYST(), SubfeatureType.TEMP_EMERGENCY_HYST),
      entry(SENSORS_SUBFEATURE_TEMP_LOWEST(), SubfeatureType.TEMP_LOWEST),
      entry(SENSORS_SUBFEATURE_TEMP_HIGHEST(), SubfeatureType.TEMP_HIGHEST),
      entry(SENSORS_SUBFEATURE_TEMP_MIN_HYST(), SubfeatureType.TEMP_MIN_HYST),
      entry(SENSORS_SUBFEATURE_TEMP_LCRIT_HYST(), SubfeatureType.TEMP_LCRIT_HYST),
      entry(SENSORS_SUBFEATURE_TEMP_ALARM(), SubfeatureType.TEMP_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_MAX_ALARM(), SubfeatureType.TEMP_MAX_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_MIN_ALARM(), SubfeatureType.TEMP_MIN_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_CRIT_ALARM(), SubfeatureType.TEMP_CRIT_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_FAULT(), SubfeatureType.TEMP_FAULT),
      entry(SENSORS_SUBFEATURE_TEMP_TYPE(), SubfeatureType.TEMP_TYPE),
      entry(SENSORS_SUBFEATURE_TEMP_OFFSET(), SubfeatureType.TEMP_OFFSET),
      entry(SENSORS_SUBFEATURE_TEMP_BEEP(), SubfeatureType.TEMP_BEEP),
      entry(SENSORS_SUBFEATURE_TEMP_EMERGENCY_ALARM(), SubfeatureType.TEMP_EMERGENCY_ALARM),
      entry(SENSORS_SUBFEATURE_TEMP_LCRIT_ALARM(), SubfeatureType.TEMP_LCRIT_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_AVERAGE(), SubfeatureType.POWER_AVERAGE),
      entry(SENSORS_SUBFEATURE_POWER_AVERAGE_HIGHEST(), SubfeatureType.POWER_AVERAGE_HIGHEST),
      entry(SENSORS_SUBFEATURE_POWER_AVERAGE_LOWEST(), SubfeatureType.POWER_AVERAGE_LOWEST),
      entry(SENSORS_SUBFEATURE_POWER_INPUT(), SubfeatureType.POWER_INPUT),
      entry(SENSORS_SUBFEATURE_POWER_INPUT_HIGHEST(), SubfeatureType.POWER_INPUT_HIGHEST),
      entry(SENSORS_SUBFEATURE_POWER_INPUT_LOWEST(), SubfeatureType.POWER_INPUT_LOWEST),
      entry(SENSORS_SUBFEATURE_POWER_CAP(), SubfeatureType.POWER_CAP),
      entry(SENSORS_SUBFEATURE_POWER_CAP_HYST(), SubfeatureType.POWER_CAP_HYST),
      entry(SENSORS_SUBFEATURE_POWER_MAX(), SubfeatureType.POWER_MAX),
      entry(SENSORS_SUBFEATURE_POWER_CRIT(), SubfeatureType.POWER_CRIT),
      entry(SENSORS_SUBFEATURE_POWER_MIN(), SubfeatureType.POWER_MIN),
      entry(SENSORS_SUBFEATURE_POWER_LCRIT(), SubfeatureType.POWER_LCRIT),
      entry(SENSORS_SUBFEATURE_POWER_RATED_MIN(), SubfeatureType.POWER_RATED_MIN),
      entry(SENSORS_SUBFEATURE_POWER_RATED_MAX(), SubfeatureType.POWER_RATED_MAX),
      entry(SENSORS_SUBFEATURE_POWER_AVERAGE_INTERVAL(), SubfeatureType.POWER_AVERAGE_INTERVAL),
      entry(SENSORS_SUBFEATURE_POWER_ALARM(), SubfeatureType.POWER_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_CAP_ALARM(), SubfeatureType.POWER_CAP_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_MAX_ALARM(), SubfeatureType.POWER_MAX_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_CRIT_ALARM(), SubfeatureType.POWER_CRIT_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_MIN_ALARM(), SubfeatureType.POWER_MIN_ALARM),
      entry(SENSORS_SUBFEATURE_POWER_LCRIT_ALARM(), SubfeatureType.POWER_LCRIT_ALARM),
      entry(SENSORS_SUBFEATURE_ENERGY_INPUT(), SubfeatureType.ENERGY_INPUT),
      entry(SENSORS_SUBFEATURE_CURR_INPUT(), SubfeatureType.CURR_INPUT),
      entry(SENSORS_SUBFEATURE_CURR_MIN(), SubfeatureType.CURR_MIN),
      entry(SENSORS_SUBFEATURE_CURR_MAX(), SubfeatureType.CURR_MAX),
      entry(SENSORS_SUBFEATURE_CURR_LCRIT(), SubfeatureType.CURR_LCRIT),
      entry(SENSORS_SUBFEATURE_CURR_CRIT(), SubfeatureType.CURR_CRIT),
      entry(SENSORS_SUBFEATURE_CURR_AVERAGE(), SubfeatureType.CURR_AVERAGE),
      entry(SENSORS_SUBFEATURE_CURR_LOWEST(), SubfeatureType.CURR_LOWEST),
      entry(SENSORS_SUBFEATURE_CURR_HIGHEST(), SubfeatureType.CURR_HIGHEST),
      entry(SENSORS_SUBFEATURE_CURR_RATED_MIN(), SubfeatureType.CURR_RATED_MIN),
      entry(SENSORS_SUBFEATURE_CURR_RATED_MAX(), SubfeatureType.CURR_RATED_MAX),
      entry(SENSORS_SUBFEATURE_CURR_ALARM(), SubfeatureType.CURR_ALARM),
      entry(SENSORS_SUBFEATURE_CURR_MIN_ALARM(), SubfeatureType.CURR_MIN_ALARM),
      entry(SENSORS_SUBFEATURE_CURR_MAX_ALARM(), SubfeatureType.CURR_MAX_ALARM),
      entry(SENSORS_SUBFEATURE_CURR_BEEP(), SubfeatureType.CURR_BEEP),
      entry(SENSORS_SUBFEATURE_CURR_LCRIT_ALARM(), SubfeatureType.CURR_LCRIT_ALARM),
      entry(SENSORS_SUBFEATURE_CURR_CRIT_ALARM(), SubfeatureType.CURR_CRIT_ALARM),
      entry(SENSORS_SUBFEATURE_HUMIDITY_INPUT(), SubfeatureType.HUMIDITY_INPUT),
      entry(SENSORS_SUBFEATURE_PWM_IO(), SubfeatureType.PWM_IO),
      entry(SENSORS_SUBFEATURE_PWM_FREQ(), SubfeatureType.PWM_FREQ),
      entry(SENSORS_SUBFEATURE_PWM_ENABLE(), SubfeatureType.PWM_ENABLE),
      entry(SENSORS_SUBFEATURE_PWM_MODE(), SubfeatureType.PWM_MODE),
      entry(SENSORS_SUBFEATURE_VID(), SubfeatureType.VID),
      entry(SENSORS_SUBFEATURE_INTRUSION_ALARM(), SubfeatureType.INTRUSION_ALARM),
      entry(SENSORS_SUBFEATURE_INTRUSION_BEEP(), SubfeatureType.INTRUSION_BEEP),
      entry(SENSORS_SUBFEATURE_BEEP_ENABLE(), SubfeatureType.BEEP_ENABLE),
      entry(SENSORS_SUBFEATURE_FREQ_INPUT(), SubfeatureType.FREQ_INPUT),
      entry(SENSORS_SUBFEATURE_UNKNOWN(), SubfeatureType.UNKNOWN)
  );

  private Libsensors5Types() {
  }

  static FeatureType featureType(int code) {
    return FEATURE_TYPES.getOrDefault(code, FeatureType.UNKNOWN);
  }

  static SubfeatureType subfeatureType(int code) {
    return SUBFEATURE_TYPES.getOrDefault(code, SubfeatureType.UNKNOWN);
  }
}

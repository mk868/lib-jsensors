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

/// Type of a {@link Subfeature}, mirrors the libsensors `sensors_subfeature_type`
public enum SubfeatureType {
  IN_INPUT,
  IN_MIN,
  IN_MAX,
  IN_LCRIT,
  IN_CRIT,
  IN_AVERAGE,
  IN_LOWEST,
  IN_HIGHEST,
  IN_ALARM,
  IN_MIN_ALARM,
  IN_MAX_ALARM,
  IN_BEEP,
  IN_LCRIT_ALARM,
  IN_CRIT_ALARM,
  FAN_INPUT,
  FAN_MIN,
  FAN_MAX,
  FAN_ALARM,
  FAN_FAULT,
  FAN_DIV,
  FAN_BEEP,
  FAN_PULSES,
  FAN_MIN_ALARM,
  FAN_MAX_ALARM,
  TEMP_INPUT,
  TEMP_MAX,
  TEMP_MAX_HYST,
  TEMP_MIN,
  TEMP_CRIT,
  TEMP_CRIT_HYST,
  TEMP_LCRIT,
  TEMP_EMERGENCY,
  TEMP_EMERGENCY_HYST,
  TEMP_LOWEST,
  TEMP_HIGHEST,
  TEMP_MIN_HYST,
  TEMP_LCRIT_HYST,
  TEMP_ALARM,
  TEMP_MAX_ALARM,
  TEMP_MIN_ALARM,
  TEMP_CRIT_ALARM,
  TEMP_FAULT,
  TEMP_TYPE,
  TEMP_OFFSET,
  TEMP_BEEP,
  TEMP_EMERGENCY_ALARM,
  TEMP_LCRIT_ALARM,
  POWER_AVERAGE,
  POWER_AVERAGE_HIGHEST,
  POWER_AVERAGE_LOWEST,
  POWER_INPUT,
  POWER_INPUT_HIGHEST,
  POWER_INPUT_LOWEST,
  POWER_CAP,
  POWER_CAP_HYST,
  POWER_MAX,
  POWER_CRIT,
  POWER_MIN,
  POWER_LCRIT,
  POWER_AVERAGE_INTERVAL,
  POWER_ALARM,
  POWER_CAP_ALARM,
  POWER_MAX_ALARM,
  POWER_CRIT_ALARM,
  POWER_MIN_ALARM,
  POWER_LCRIT_ALARM,
  ENERGY_INPUT,
  CURR_INPUT,
  CURR_MIN,
  CURR_MAX,
  CURR_LCRIT,
  CURR_CRIT,
  CURR_AVERAGE,
  CURR_LOWEST,
  CURR_HIGHEST,
  CURR_ALARM,
  CURR_MIN_ALARM,
  CURR_MAX_ALARM,
  CURR_BEEP,
  CURR_LCRIT_ALARM,
  CURR_CRIT_ALARM,
  HUMIDITY_INPUT,
  VID,
  INTRUSION_ALARM,
  INTRUSION_BEEP,
  BEEP_ENABLE,
  /// The type is unknown to JSensors, e.g. added in a newer libsensors version
  UNKNOWN
}

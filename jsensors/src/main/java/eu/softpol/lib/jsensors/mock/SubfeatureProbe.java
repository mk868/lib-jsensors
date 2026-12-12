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

import java.util.function.DoubleSupplier;

/// Controls the value of a mocked [eu.softpol.lib.jsensors.Subfeature].
///
/// Changes are visible to the code under test immediately, also when it reads on another thread.
///
/// @see JSensorsMock#subfeature(String, String)
public interface SubfeatureProbe {

  /// Sets the value returned by [eu.softpol.lib.jsensors.Subfeature#read()], ignored while a read
  /// callback is set.
  ///
  /// @param value the value, in the libsensors units, e.g. °C
  void setValue(double value);

  /// Sets a callback called on every read, its result is returned instead of the value.
  ///
  /// An exception thrown by the callback reaches the code under test, throw
  /// [eu.softpol.lib.jsensors.JSensorsException] to simulate a failing sensor.
  ///
  /// @param callback computes the value on every read
  void setReadCallback(DoubleSupplier callback);

  /// Removes the read callback, reads return the value again.
  void clearReadCallback();
}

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

import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.libsensors_h;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

/// @param chip   the `sensors_chip_name` owned by libsensors, valid until `sensors_cleanup`
/// @param number the subfeature number used by `sensors_get_value`
record Libsensors5Subfeature(
    String name,
    SubfeatureType type,
    boolean readable,
    boolean writable,
    MemorySegment chip,
    int number
) implements Subfeature {

  @Override
  public double read() {
    synchronized (Libsensors5JSensors.LOCK) {
      try (var arena = Arena.ofConfined()) {
        var value = arena.allocate(libsensors_h.C_DOUBLE);
        int err = libsensors_h.sensors_get_value(chip, number, value);
        if (err != 0) {
          throw new JSensorsException("Cannot read %s: %s"
              .formatted(name, Libsensors5JSensors.strerror(err)));
        }
        return value.get(libsensors_h.C_DOUBLE, 0);
      }
    }
  }

  /// Skips the native handles, `chip` and `number` mean nothing to the user
  @Override
  public String toString() {
    return "Libsensors5Subfeature[name=%s, type=%s, readable=%s, writable=%s]"
        .formatted(name, type, readable, writable);
  }
}

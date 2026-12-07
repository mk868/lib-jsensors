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

import static eu.softpol.lib.jsensors.internal.FFMUtil.toNonNullString;
import static eu.softpol.lib.jsensors.internal.LibDiscovery.LIBSENSORS_5;
import static eu.softpol.lib.jsensors.internal.LibDiscovery.tryToInitLibrary;

import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.libsensors_h;
import java.lang.foreign.MemorySegment;
import org.jspecify.annotations.Nullable;

public final class Libsensors5JSensors implements JSensors {

  /// libsensors is not thread-safe and keeps global state, every native call goes through it
  static final Object LOCK = new Object();

  private static @Nullable Libsensors5JSensors instance;

  private Libsensors5JSensors() {
  }

  /// Initializes libsensors on the first call, `sensors_cleanup` is never called because it would
  /// invalidate the chip and feature pointers held by Java objects.
  ///
  /// @return the only instance
  /// @throws JSensorsException if the library cannot be opened or initialized
  public static JSensors getInstance() {
    synchronized (LOCK) {
      var result = instance;
      if (result == null) {
        tryToInitLibrary(libsensors_h.class, LIBSENSORS_5);
        // NULL: the default configuration, /etc/sensors3.conf and /etc/sensors.d
        int err = libsensors_h.sensors_init(MemorySegment.NULL);
        if (err != 0) {
          throw new JSensorsException("Cannot initialize libsensors: " + strerror(err));
        }
        result = new Libsensors5JSensors();
        instance = result;
      }
      return result;
    }
  }

  @Override
  public String version() {
    return toNonNullString(libsensors_h.libsensors_version());
  }

  static String strerror(int errnum) {
    return toNonNullString(libsensors_h.sensors_strerror(errnum));
  }
}

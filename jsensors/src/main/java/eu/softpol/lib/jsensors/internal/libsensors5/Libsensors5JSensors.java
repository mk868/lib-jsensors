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

import static eu.softpol.lib.jsensors.internal.FFMUtil.free;
import static eu.softpol.lib.jsensors.internal.FFMUtil.isNull;
import static eu.softpol.lib.jsensors.internal.FFMUtil.toNonNullString;
import static eu.softpol.lib.jsensors.internal.FFMUtil.toNullableString;
import static eu.softpol.lib.jsensors.internal.LibDiscovery.LIBSENSORS_5;
import static eu.softpol.lib.jsensors.internal.LibDiscovery.tryToInitLibrary;

import eu.softpol.lib.jsensors.Chip;
import eu.softpol.lib.jsensors.Feature;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.libsensors_h;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.sensors_chip_name;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.sensors_feature;
import eu.softpol.lib.jsensors.internal.ffm.libsensors5.sensors_subfeature;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class Libsensors5JSensors implements JSensors {

  /// libsensors is not thread-safe and keeps global state, every native call goes through it
  static final Object LOCK = new Object();

  private static @Nullable Libsensors5JSensors instance;

  private static final int CHIP_NAME_MAX_LENGTH = 256;

  private final List<Chip> chips;

  private Libsensors5JSensors(List<Chip> chips) {
    this.chips = chips;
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
        result = new Libsensors5JSensors(readChips());
        instance = result;
      }
      return result;
    }
  }

  @Override
  public String version() {
    return toNonNullString(libsensors_h.libsensors_version());
  }

  @Override
  public List<Chip> chips() {
    return chips;
  }

  /// Must be called with the {@link #LOCK} held
  private static List<Chip> readChips() {
    try (var arena = Arena.ofConfined()) {
      var nr = arena.allocate(libsensors_h.C_INT);
      var chips = new ArrayList<Chip>();
      MemorySegment chip;
      while (!isNull(chip = libsensors_h.sensors_get_detected_chips(MemorySegment.NULL, nr))) {
        chips.add(new Libsensors5Chip(
            chipName(chip, arena),
            toNullableString(libsensors_h.sensors_get_adapter_name(sensors_chip_name.bus(chip))),
            readFeatures(chip, arena)
        ));
      }
      return List.copyOf(chips);
    }
  }

  private static String chipName(MemorySegment chip, Arena arena) {
    var buffer = arena.allocate(CHIP_NAME_MAX_LENGTH);
    int length = libsensors_h.sensors_snprintf_chip_name(buffer, buffer.byteSize(), chip);
    if (length < 0 || length >= buffer.byteSize()) {
      throw new JSensorsException("Cannot get the chip name: " + strerror(length));
    }
    return toNonNullString(buffer);
  }

  private static List<Feature> readFeatures(MemorySegment chip, Arena arena) {
    var nr = arena.allocate(libsensors_h.C_INT);
    var features = new ArrayList<Feature>();
    MemorySegment feature;
    while (!isNull(feature = libsensors_h.sensors_get_features(chip, nr))) {
      var name = toNonNullString(sensors_feature.name(feature));
      features.add(new Libsensors5Feature(
          name,
          label(chip, feature, name),
          Libsensors5Types.featureType(sensors_feature.type(feature)),
          readSubfeatures(chip, feature, arena)));
    }
    return features;
  }

  private static String label(MemorySegment chip, MemorySegment feature, String name) {
    var label = libsensors_h.sensors_get_label(chip, feature);
    if (isNull(label)) { // allocation failed in libsensors
      return name;
    }
    try {
      return toNonNullString(label);
    } finally {
      free(label);
    }
  }

  private static List<Subfeature> readSubfeatures(MemorySegment chip, MemorySegment feature,
      Arena arena) {
    var nr = arena.allocate(libsensors_h.C_INT);
    var subfeatures = new ArrayList<Subfeature>();
    MemorySegment subfeature;
    while (!isNull(subfeature = libsensors_h.sensors_get_all_subfeatures(chip, feature, nr))) {
      int flags = sensors_subfeature.flags(subfeature);
      subfeatures.add(new Libsensors5Subfeature(
          toNonNullString(sensors_subfeature.name(subfeature)),
          Libsensors5Types.subfeatureType(sensors_subfeature.type(subfeature)),
          (flags & libsensors_h.SENSORS_MODE_R()) != 0,
          (flags & libsensors_h.SENSORS_MODE_W()) != 0,
          chip,
          sensors_subfeature.number(subfeature)));
    }
    return subfeatures;
  }

  static String strerror(int errnum) {
    return toNonNullString(libsensors_h.sensors_strerror(errnum));
  }
}

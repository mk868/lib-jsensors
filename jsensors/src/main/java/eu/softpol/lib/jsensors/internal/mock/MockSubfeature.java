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
package eu.softpol.lib.jsensors.internal.mock;

import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;

record MockSubfeature(
    String name,
    SubfeatureType type,
    boolean readable,
    boolean writable,
    MockSubfeatureProbe probe
) implements Subfeature {

  @Override
  public double read() {
    if (!readable) {
      throw new JSensorsException("Cannot read %s: Can't read".formatted(name));
    }
    return probe.readValue();
  }

  /// Skips the probe, it means nothing to the code under test
  @Override
  public String toString() {
    return "MockSubfeature[name=%s, type=%s, readable=%s, writable=%s]"
        .formatted(name, type, readable, writable);
  }
}

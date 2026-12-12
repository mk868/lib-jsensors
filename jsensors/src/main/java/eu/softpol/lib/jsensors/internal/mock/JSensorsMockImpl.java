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

import static eu.softpol.lib.jsensors.internal.ArgCheck.checkNonNull;

import eu.softpol.lib.jsensors.Chip;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.mock.JSensorsMock;
import eu.softpol.lib.jsensors.mock.SubfeatureProbe;
import java.util.List;
import java.util.Map;

final class JSensorsMockImpl implements JSensorsMock {

  private final JSensors jsensors;
  /// chip name -> subfeature name -> probe
  private final Map<String, Map<String, MockSubfeatureProbe>> probes;

  JSensorsMockImpl(List<Chip> chips, String version,
      Map<String, Map<String, MockSubfeatureProbe>> probes) {
    this.jsensors = new MockJSensors(chips, version);
    this.probes = Map.copyOf(probes);
  }

  @Override
  public JSensors jsensors() {
    return jsensors;
  }

  @Override
  public SubfeatureProbe subfeature(String chipName, String subfeatureName) {
    checkNonNull(chipName, "chipName");
    checkNonNull(subfeatureName, "subfeatureName");
    var chipProbes = probes.get(chipName);
    if (chipProbes == null) {
      throw new IllegalArgumentException("Chip '%s' not found".formatted(chipName));
    }
    var probe = chipProbes.get(subfeatureName);
    if (probe == null) {
      throw new IllegalArgumentException("Subfeature '%s' not found in chip '%s'"
          .formatted(subfeatureName, chipName));
    }
    return probe;
  }
}

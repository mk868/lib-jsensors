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
import org.jspecify.annotations.Nullable;

/// A chip detected by libsensors, e.g. a temperature sensor of the CPU
///
/// @param name     the chip name as printed by the `sensors` command, e.g. `coretemp-isa-0000`
/// @param adapter  the name of the bus adapter, e.g. `ISA adapter`, `null` if unknown
/// @param features the features of the chip
public record Chip(String name, @Nullable String adapter, List<Feature> features) {

  public Chip {
    features = List.copyOf(features);
  }
}

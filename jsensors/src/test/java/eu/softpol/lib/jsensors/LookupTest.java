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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class LookupTest {

  record TestFeature(String name, String label, FeatureType type, List<Subfeature> subfeatures)
      implements Feature {

  }

  record TestChip(String name, @Nullable String adapter, List<Feature> features)
      implements Chip {

  }

  record TestJSensors(String version, List<Chip> chips) implements JSensors {

  }

  private static final Feature TEMP1 = new TestFeature("temp1", "Package id 0", FeatureType.TEMP,
      List.of());
  private static final Feature TEMP2 = new TestFeature("temp2", "Core 0", FeatureType.TEMP,
      List.of());
  private static final Chip CORETEMP = new TestChip("coretemp-isa-0000", "ISA adapter",
      List.of(TEMP1, TEMP2));
  private static final Chip NVME = new TestChip("nvme-pci-0100", "PCI adapter", List.of());
  private static final JSensors JSENSORS = new TestJSensors("3.6.0", List.of(CORETEMP, NVME));

  @Test
  void chip_findsByName() {
    assertThat(JSENSORS.chip("nvme-pci-0100")).containsSame(NVME);
  }

  @Test
  void chip_emptyWhenNotFound() {
    assertThat(JSENSORS.chip("coretemp")).isEmpty(); // a prefix is not a name
  }

  @Test
  void feature_findsByName() {
    assertThat(CORETEMP.feature("temp2")).containsSame(TEMP2);
  }

  @Test
  void feature_emptyWhenNotFound() {
    assertThat(CORETEMP.feature("Core 0")).isEmpty(); // a label is not a name
  }
}

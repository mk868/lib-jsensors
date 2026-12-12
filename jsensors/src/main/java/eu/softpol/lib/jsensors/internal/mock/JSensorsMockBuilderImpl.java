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
import eu.softpol.lib.jsensors.Feature;
import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;
import eu.softpol.lib.jsensors.mock.JSensorsMock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import org.jspecify.annotations.Nullable;

public class JSensorsMockBuilderImpl implements JSensorsMock.Builder {

  private final List<Chip> chips = new ArrayList<>();
  /// chip name -> subfeature name -> probe, also detects duplicate names
  private final Map<String, Map<String, MockSubfeatureProbe>> probes = new HashMap<>();
  private String version = "mock";

  @Override
  public JSensorsMock.Builder chip(String name, Consumer<JSensorsMock.ChipBuilder> chipBuilder) {
    checkNonNull(name, "name");
    checkNonNull(chipBuilder, "chipBuilder");
    if (probes.containsKey(name)) {
      throw new IllegalArgumentException("Duplicate chip '%s'".formatted(name));
    }
    var builder = new ChipBuilderImpl(name);
    chipBuilder.accept(builder);
    chips.add(new MockChip(name, builder.adapter, builder.features));
    probes.put(name, Map.copyOf(builder.probes));
    return this;
  }

  @Override
  public JSensorsMock.Builder version(String version) {
    checkNonNull(version, "version");
    this.version = version;
    return this;
  }

  @Override
  public JSensorsMock build() {
    return new JSensorsMockImpl(chips, version, probes);
  }

  private static class ChipBuilderImpl implements JSensorsMock.ChipBuilder {

    private final String name;
    private @Nullable String adapter;
    private final List<Feature> features = new ArrayList<>();
    private final Set<String> featureNames = new HashSet<>();
    private final Map<String, MockSubfeatureProbe> probes = new HashMap<>();

    private ChipBuilderImpl(String name) {
      this.name = name;
    }

    @Override
    public JSensorsMock.ChipBuilder adapter(String adapter) {
      checkNonNull(adapter, "adapter");
      this.adapter = adapter;
      return this;
    }

    @Override
    public JSensorsMock.ChipBuilder feature(String name, FeatureType type,
        Consumer<JSensorsMock.FeatureBuilder> featureBuilder) {
      checkNonNull(name, "name");
      checkNonNull(type, "type");
      checkNonNull(featureBuilder, "featureBuilder");
      if (!featureNames.add(name)) {
        throw new IllegalArgumentException(
            "Duplicate feature '%s' in chip '%s'".formatted(name, this.name));
      }
      var builder = new FeatureBuilderImpl(this);
      featureBuilder.accept(builder);
      features.add(new MockFeature(
          name, Objects.requireNonNullElse(builder.label, name), type, builder.subfeatures));
      return this;
    }

    private void addSubfeature(MockSubfeature subfeature, List<Subfeature> target) {
      if (probes.putIfAbsent(subfeature.name(), subfeature.probe()) != null) {
        throw new IllegalArgumentException(
            "Duplicate subfeature '%s' in chip '%s'".formatted(subfeature.name(), name));
      }
      target.add(subfeature);
    }
  }

  private static class FeatureBuilderImpl implements JSensorsMock.FeatureBuilder {

    private final ChipBuilderImpl chip;
    private @Nullable String label;
    private final List<Subfeature> subfeatures = new ArrayList<>();

    private FeatureBuilderImpl(ChipBuilderImpl chip) {
      this.chip = chip;
    }

    @Override
    public JSensorsMock.FeatureBuilder label(String label) {
      checkNonNull(label, "label");
      this.label = label;
      return this;
    }

    @Override
    public JSensorsMock.FeatureBuilder subfeature(String name, SubfeatureType type) {
      return subfeature(name, type, s -> {
      });
    }

    @Override
    public JSensorsMock.FeatureBuilder subfeature(String name, SubfeatureType type,
        double value) {
      return subfeature(name, type, s -> s.value(value));
    }

    @Override
    public JSensorsMock.FeatureBuilder subfeature(String name, SubfeatureType type,
        Consumer<JSensorsMock.SubfeatureBuilder> subfeatureBuilder) {
      checkNonNull(name, "name");
      checkNonNull(type, "type");
      checkNonNull(subfeatureBuilder, "subfeatureBuilder");
      var builder = new SubfeatureBuilderImpl();
      subfeatureBuilder.accept(builder);
      chip.addSubfeature(new MockSubfeature(name, type, builder.readable, builder.writable,
          new MockSubfeatureProbe(builder.value, builder.readCallback)), subfeatures);
      return this;
    }
  }

  private static class SubfeatureBuilderImpl implements JSensorsMock.SubfeatureBuilder {

    private boolean readable = true;
    private boolean writable = false;
    private double value;
    private @Nullable DoubleSupplier readCallback;

    @Override
    public JSensorsMock.SubfeatureBuilder readable(boolean readable) {
      this.readable = readable;
      return this;
    }

    @Override
    public JSensorsMock.SubfeatureBuilder writable(boolean writable) {
      this.writable = writable;
      return this;
    }

    @Override
    public JSensorsMock.SubfeatureBuilder value(double value) {
      this.value = value;
      return this;
    }

    @Override
    public JSensorsMock.SubfeatureBuilder readCallback(DoubleSupplier callback) {
      checkNonNull(callback, "callback");
      this.readCallback = callback;
      return this;
    }
  }
}

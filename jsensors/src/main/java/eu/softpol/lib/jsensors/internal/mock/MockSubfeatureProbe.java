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

import eu.softpol.lib.jsensors.mock.SubfeatureProbe;
import java.util.function.DoubleSupplier;
import org.jspecify.annotations.Nullable;

/// Tests usually change the value on their own thread while the code under test reads it on
/// another one, hence `volatile`
final class MockSubfeatureProbe implements SubfeatureProbe {

  private volatile double value;
  private volatile @Nullable DoubleSupplier readCallback;

  MockSubfeatureProbe(double value, @Nullable DoubleSupplier readCallback) {
    this.value = value;
    this.readCallback = readCallback;
  }

  @Override
  public void setValue(double value) {
    this.value = value;
  }

  @Override
  public void setReadCallback(DoubleSupplier callback) {
    checkNonNull(callback, "callback");
    this.readCallback = callback;
  }

  @Override
  public void clearReadCallback() {
    this.readCallback = null;
  }

  double readValue() {
    var callback = readCallback;
    return callback == null ? value : callback.getAsDouble();
  }
}

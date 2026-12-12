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
package eu.softpol.lib.jsensors.internal;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "eu.softpol.lib.jsensors",
    importOptions = ImportOption.DoNotIncludeTests.class)
class InternalArchTest {

  @ArchTest
  static final ArchRule only_libsensors5_should_use_ffm_libsensors5 =
      classes()
          .that().resideInAPackage("eu.softpol.lib.jsensors.internal.ffm.libsensors5..")
          .should().onlyBeAccessed().byClassesThat()
          .resideInAnyPackage(
              "eu.softpol.lib.jsensors.internal.libsensors5..",
              "eu.softpol.lib.jsensors.internal.ffm.libsensors5.."
          );

  /// the mock must work without libsensors installed
  @ArchTest
  static final ArchRule mock_should_not_use_native_code =
      noClasses()
          .that().resideInAnyPackage(
              "eu.softpol.lib.jsensors.mock..",
              "eu.softpol.lib.jsensors.internal.mock.."
          )
          .should().dependOnClassesThat().resideInAnyPackage(
              "eu.softpol.lib.jsensors.internal.libsensors5..",
              "eu.softpol.lib.jsensors.internal.ffm..",
              "java.lang.foreign.."
          );

  @ArchTest
  static final ArchRule libsensors5_and_mock_should_not_depend_on_each_other =
      slices()
          .matching("eu.softpol.lib.jsensors.internal.(libsensors5|mock)..")
          .should()
          .notDependOnEachOther();
}

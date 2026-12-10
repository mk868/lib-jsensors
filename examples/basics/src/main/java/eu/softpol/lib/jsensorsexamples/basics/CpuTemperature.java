package eu.softpol.lib.jsensorsexamples.basics;

import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.SubfeatureType;

/// Prints the CPU temperature: the first temperature of the `coretemp` (Intel) or `k10temp` (AMD)
/// chip, i.e. `Package id 0` or `Tctl`
public class CpuTemperature {

  public static void main(String[] args) {
    JSensors jsensors = JSensors.getInstance();

    var input = jsensors.chips().stream()
        .filter(chip -> chip.name().startsWith("coretemp") || chip.name().startsWith("k10temp"))
        .flatMap(chip -> chip.features().stream())
        .filter(feature -> feature.type() == FeatureType.TEMP)
        .flatMap(feature -> feature.subfeature(SubfeatureType.TEMP_INPUT).stream())
        .findFirst();

    if (input.isEmpty()) {
      System.err.println("CPU temperature sensor not found");
      System.exit(1);
    }
    System.out.printf("CPU: %.1f°C%n", input.get().read());
  }
}

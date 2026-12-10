package eu.softpol.lib.jsensorsexamples.basics;

import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.JSensorsException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/// Prints all raw subfeature values similar to the `sensors -u` command
public class SensorsRaw {

  public static void main(String[] args) {
    for (var chip : JSensors.getInstance().chips()) {
      System.out.printf("%s%nAdapter: %s%n", chip.name(), chip.adapter());
      for (var feature : chip.features()) {
        System.out.printf("%s:%n", feature.label());
        for (var sub : feature.subfeatures()) {
          if (!sub.readable()) {
            continue;
          }
          try {
            // exact binary rounding like C printf("%.3f")
            var value = new BigDecimal(sub.read()).setScale(3, RoundingMode.HALF_EVEN);
            System.out.printf("  %s: %s%n", sub.name(), value);
          } catch (JSensorsException | NumberFormatException e) {
            System.err.printf("ERROR: Can't get value of subfeature %s: %s%n", sub.name(),
                e.getMessage());
          }
        }
      }
      System.out.println();
    }
  }
}

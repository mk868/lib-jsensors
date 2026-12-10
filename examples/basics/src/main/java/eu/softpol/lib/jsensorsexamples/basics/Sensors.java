package eu.softpol.lib.jsensorsexamples.basics;

import static eu.softpol.lib.jsensors.SubfeatureType.CURR_CRIT;
import static eu.softpol.lib.jsensors.SubfeatureType.CURR_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.CURR_MAX;
import static eu.softpol.lib.jsensors.SubfeatureType.CURR_MIN;
import static eu.softpol.lib.jsensors.SubfeatureType.ENERGY_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.FAN_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.FAN_MAX;
import static eu.softpol.lib.jsensors.SubfeatureType.FAN_MIN;
import static eu.softpol.lib.jsensors.SubfeatureType.HUMIDITY_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.IN_CRIT;
import static eu.softpol.lib.jsensors.SubfeatureType.IN_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.IN_MAX;
import static eu.softpol.lib.jsensors.SubfeatureType.IN_MIN;
import static eu.softpol.lib.jsensors.SubfeatureType.POWER_CRIT;
import static eu.softpol.lib.jsensors.SubfeatureType.POWER_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.POWER_MAX;
import static eu.softpol.lib.jsensors.SubfeatureType.TEMP_CRIT;
import static eu.softpol.lib.jsensors.SubfeatureType.TEMP_INPUT;
import static eu.softpol.lib.jsensors.SubfeatureType.TEMP_MAX;
import static eu.softpol.lib.jsensors.SubfeatureType.TEMP_MIN;

import eu.softpol.lib.jsensors.Feature;
import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensors.Subfeature;
import eu.softpol.lib.jsensors.SubfeatureType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

/// Prints all chips similar to the `sensors` command
public class Sensors {

  public static void main(String[] args) {
    var jsensors = JSensors.getInstance();
    for (var chip : jsensors.chips()) {
      System.out.printf("%s%nAdapter: %s%n", chip.name(), chip.adapter());
      for (var feature : chip.features()) {
        printFeature(feature);
      }
      System.out.println();
    }
  }

  private static void printFeature(Feature feature) {
    System.out.printf("%-15s", feature.label() + ":");
    switch (feature.type()) {
      case TEMP -> print(feature, TEMP_INPUT, List.of(TEMP_MIN, TEMP_MAX, TEMP_CRIT), "°C", 1);
      case IN -> print(feature, IN_INPUT, List.of(IN_MIN, IN_MAX, IN_CRIT), " V", 2);
      case CURR -> print(feature, CURR_INPUT, List.of(CURR_MIN, CURR_MAX, CURR_CRIT), " A", 3);
      case FAN -> print(feature, FAN_INPUT, List.of(FAN_MIN, FAN_MAX), " RPM", 0);
      case POWER -> print(feature, POWER_INPUT, List.of(POWER_MAX, POWER_CRIT), " W", 2);
      case ENERGY -> print(feature, ENERGY_INPUT, List.of(), " J", 2);
      case HUMIDITY -> print(feature, HUMIDITY_INPUT, List.of(), " %RH", 1);
      default -> feature.subfeatures().stream()
          .filter(Subfeature::readable)
          .forEach(s -> System.out.printf("%s=%s ", s.type(), value(s, "", 3)));
    }
    for (var sub : feature.subfeatures()) {
      if (sub.type().name().endsWith("_ALARM") && read(sub).filter(v -> v != 0).isPresent()) {
        System.out.printf("  ALARM (%s)", sub.type());
      }
    }
    System.out.println();
  }

  private static void print(Feature feature, SubfeatureType input,
      List<SubfeatureType> limits, String unit, int decimals) {
    feature.subfeature(input)
        .ifPresent(s -> System.out.print(value(s, unit, decimals)));
    var joiner = new StringJoiner(", ", "  (", ")").setEmptyValue("");
    for (var limit : limits) {
      feature.subfeature(limit)
          .ifPresent(s -> joiner.add(limit + " = " + value(s, unit, decimals)));
    }
    System.out.print(joiner);
  }

  private static Optional<Double> read(Subfeature sub) {
    try {
      return sub.readable() ? Optional.of(sub.read()) : Optional.empty();
    } catch (JSensorsException e) {
      return Optional.empty();
    }
  }

  /// Rounds the exact binary value like C `printf`, e.g. 81.85 is 81.8 (Java's `%.1f` gives 81.9)
  private static String value(Subfeature sub, String unit, int decimals) {
    return read(sub)
        .filter(Double::isFinite)
        .map(v -> new BigDecimal(v).setScale(decimals, RoundingMode.HALF_EVEN) + unit)
        .orElse("N/A");
  }
}

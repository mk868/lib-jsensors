package eu.softpol.lib.jsensorsit;

import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensorsit.support.TestChip;
import eu.softpol.lib.jsensorsit.support.TestFeature;
import java.util.List;

// describes the test platform, `sensors -u` on the board
public class Defs {

  private static final TestFeature TEMP1 = new TestFeature(
      "temp1",
      "temp1",
      FeatureType.TEMP,
      List.of("temp1_input"));
  // label from docker/it-labels.conf, UTF-8 on purpose
  private static final TestFeature GPU_TEMP1 = new TestFeature(
      "temp1",
      "GPU température",
      FeatureType.TEMP,
      List.of("temp1_input"));

  private static final TestChip CHIP_CPU_THERMAL = new TestChip(
      "cpu_thermal-virtual-0",
      "Virtual device",
      List.of(TEMP1));
  private static final TestChip CHIP_GPU_THERMAL = new TestChip(
      "gpu_thermal-virtual-0",
      "Virtual device",
      List.of(GPU_TEMP1));

  // chips in the system
  public static final List<TestChip> CHIPS = List.of(
      CHIP_CPU_THERMAL,
      CHIP_GPU_THERMAL
  );

  // plausible temperatures of a running board, °C
  public static final double MIN_TEMPERATURE = 0;
  public static final double MAX_TEMPERATURE = 125;

  private Defs() {
  }
}

package eu.softpol.lib.jsensorsit.launcher;

import eu.softpol.lib.jsensorsit.ItTags;
import java.util.List;

public record TestEnvironment(
    String name,
    String image,
    String tagExpression
) {

  public static final List<TestEnvironment> ALL = List.of(
      new TestEnvironment(
          "libsensors-5",
          "lib-jsensors-it:libsensors5",
          "%s & %s".formatted(ItTags.CONTAINER_IT, ItTags.LIBSENSORS_5)
      ),
      new TestEnvironment(
          "no-libsensors",
          "lib-jsensors-it:no-libsensors",
          "%s & %s".formatted(ItTags.CONTAINER_IT, ItTags.NO_LIBSENSORS)
      )
  );

  @Override
  public String toString() {
    return "%s (%s)".formatted(name, image);
  }
}

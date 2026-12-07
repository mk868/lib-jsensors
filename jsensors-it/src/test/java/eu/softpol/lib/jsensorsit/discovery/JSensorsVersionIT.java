package eu.softpol.lib.jsensorsit.discovery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import eu.softpol.lib.jsensors.JSensors;
import eu.softpol.lib.jsensors.JSensorsException;
import eu.softpol.lib.jsensorsit.support.annotation.Libsensors5IT;
import eu.softpol.lib.jsensorsit.support.annotation.NoLibsensorsIT;
import org.junit.jupiter.api.Test;

public class JSensorsVersionIT {

  @Libsensors5IT
  @Test
  void should_version_return_v3_version() {
    var jsensors = JSensors.getInstance();
    assertThat(jsensors.version()).startsWith("3.6.");
  }

  @Libsensors5IT
  @Test
  void should_getInstance_return_same_instance() {
    assertThat(JSensors.getInstance()).isSameAs(JSensors.getInstance());
  }

  @NoLibsensorsIT
  @Test
  void should_getInstance_throw_exception() {
    assertThatThrownBy(() -> JSensors.getInstance())
        .isInstanceOf(JSensorsException.class)
        .hasMessageStartingWith("Cannot open libsensors.so.5.");
  }
}

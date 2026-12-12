package eu.softpol.lib.jsensorsit.launcher;

import eu.softpol.lib.jsensorsit.ItTags;
import java.io.IOException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/// Builds the native tests only, then run on the test board by [NativeContainerMatrixIT] with
/// `-Djsensors.it.native.prebuilt=true`.
@Tag(ItTags.NATIVE_BUILD)
class NativeBuildIT {

  @Test
  void buildNativeTests() throws IOException {
    NativeTests.build();
  }
}

package eu.softpol.lib.jsensorsit.support;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record TestChip(
    String name,
    @Nullable String adapter,
    List<TestFeature> features
) {

}

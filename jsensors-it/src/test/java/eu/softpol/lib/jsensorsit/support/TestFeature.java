package eu.softpol.lib.jsensorsit.support;

import eu.softpol.lib.jsensors.FeatureType;
import java.util.List;

public record TestFeature(
    String name,
    String label,
    FeatureType type,
    List<String> subfeatures
) {

}

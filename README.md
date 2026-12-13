# JSensors

[![Maven Central](https://img.shields.io/maven-central/v/eu.soft-pol.lib.jsensors/jsensors.svg)](https://central.sonatype.com/artifact/eu.soft-pol.lib.jsensors/jsensors)
[![Javadoc](https://javadoc.io/badge2/eu.soft-pol.lib.jsensors/jsensors/javadoc.svg)](https://javadoc.io/doc/eu.soft-pol.lib.jsensors/jsensors)
[![Build](https://github.com/mk868/lib-jsensors/actions/workflows/maven.yml/badge.svg)](https://github.com/mk868/lib-jsensors/actions/workflows/maven.yml)
[![License](https://img.shields.io/github/license/mk868/lib-jsensors)](https://github.com/mk868/lib-jsensors/blob/main/LICENSE)

The [libsensors](https://github.com/lm-sensors/lm-sensors) (lm-sensors) bindings for Java using
the [Java 22 FFM API](https://docs.oracle.com/en/java/javase/22/core/foreign-function-and-memory-api.html).

Key features:

* FFM + jextract
* JPMS
* JSpecify annotations
* Thread-safe
* [GraalVM Native Image](#graalvm-native-image) support

The API allows you to:

- List the chips detected by libsensors, e.g. `coretemp-isa-0000`
- List their features (temperatures, voltages, fans, power, ...) with labels from the configuration
- Read the values: temperatures in °C, voltages in V, fan speeds in RPM, etc.

## Usage

Add the library to your project:

```xml

<dependency>
  <groupId>eu.soft-pol.lib.jsensors</groupId>
  <artifactId>jsensors</artifactId>
  <version>1.1.0</version>
</dependency>
```

If you are using JPMS, add `requires` to your `module-info.java` file:

```java
module yourapp {
  requires eu.softpol.lib.jsensors;
}
```

The sample code printing all temperatures:

```java
import eu.softpol.lib.jsensors.FeatureType;
import eu.softpol.lib.jsensors.JSensors;

public static void main(final String[] args) {
  for (var chip : JSensors.getInstance().chips()) {
    for (var feature : chip.features()) {
      if (feature.type() == FeatureType.TEMP) {
        feature.input().ifPresent(input ->
            System.out.printf("%s %s: %.1f°C%n", chip.name(), feature.label(), input.read()));
      }
    }
  }
}
```

For more examples, see [examples/basics](examples/basics).

The chips are read once, when `JSensors.getInstance()` is called for the first time. Chips added
later are not visible until the JVM restarts.

To grant native access for the JSensors library, use the following parameter with the `java`
command:

```
--enable-native-access=eu.softpol.lib.jsensors
```

[More info](https://openjdk.org/jeps/472#Enabling-native-access)

## System preparation

### Install libsensors

Install the libsensors runtime library. The `lm-sensors` package adds the `sensors` command,
useful to check what the library will see.

On Debian/Ubuntu:

```shell
apt install libsensors5 lm-sensors
```

Run `sensors` to list the detected chips. JSensors reports the same chips, features and labels.

No special permissions are needed, the sensor values are read from `/sys/class/hwmon`, which is
readable by all users.

### Configuration

libsensors loads its default configuration: `/etc/sensors3.conf` and the files in `/etc/sensors.d`.
The `label`, `compute` and `ignore` statements apply to JSensors the same way they apply to the
`sensors` command.

### Loading libsensors

JSensors opens `libsensors.so.5` (lm-sensors 3.5 and newer) with the system dynamic linker
(`dlopen`), the same way a C program does.

To check whether the dynamic linker can find it:

```shell
ldconfig -p | grep libsensors
```

If the library is installed outside the standard directories, point `LD_LIBRARY_PATH` to its
directory:

```shell
export LD_LIBRARY_PATH=/opt/lm-sensors/lib
```

## GraalVM Native Image

JSensors can be compiled into a native executable
with [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/) 25 or
newer, where the FFM API is enabled by default.

Grant native access at build time, e.g. when the application is on the class path:

```shell
native-image --enable-native-access=ALL-UNNAMED -cp app.jar:jsensors.jar com.example.Main
```

On the module path use `--enable-native-access=eu.softpol.lib.jsensors` instead.

The native executable loads libsensors the same way as the JVM, see
[Loading libsensors](#loading-libsensors).

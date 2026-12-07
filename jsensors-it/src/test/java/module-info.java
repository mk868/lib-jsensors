import org.jspecify.annotations.NullMarked;

@NullMarked
open module eu.softpol.lib.jsensorsit {
  requires eu.softpol.lib.jsensors;

  requires org.jspecify;
  requires org.assertj.core;
  requires transitive org.junit.jupiter.engine;
  requires org.junit.jupiter.params;
  requires testcontainers;
  requires com.github.dockerjava.api;
}

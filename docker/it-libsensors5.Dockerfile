FROM eclipse-temurin:25-jdk

# runtime library only, JSensors must not need libsensors-dev
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
      ca-certificates libsensors5 \
 && ldconfig -p | grep 'libsensors\.so\.5' \
 && rm -rf /var/lib/apt/lists/*

COPY docker/it-labels.conf /etc/sensors.d/jsensors-it.conf

FROM eclipse-temurin:21-jdk

RUN mkdir /application

WORKDIR /application
ENTRYPOINT ["java", "-jar", "target/engine-under-test.jar", "server", "config/config-docker.yml"]
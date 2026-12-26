FROM eclipse-temurin:21-jdk
RUN mkdir /application

WORKDIR /application

ENTRYPOINT ["java", "-jar", "target/drop-unit-simulator.jar", "--spring.profiles.active=docker"]
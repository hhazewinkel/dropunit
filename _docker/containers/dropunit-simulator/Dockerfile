FROM eclipse-temurin:21-jdk
RUN mkdir /application

WORKDIR /application

ENTRYPOINT ["java", "-jar", "target/dropunit-simulator.jar", "--spring.profiles.active=docker"]
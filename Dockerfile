#FROM eclipse-temurin:17-jdk-jammy
FROM openjdk:17
EXPOSE 8080
ADD target/D387_sample_code-0.0.2-SNAPSHOT.jar hotel-app.jar
ENTRYPOINT ["java", "-jar", "hotel-app.jar"]
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY . .
RUN chmod +x ./gradlew
RUN ./gradlew bootJar -x test --no-daemon
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "build/libs/beer-club-0.0.1-SNAPSHOT.jar"]

FROM eclipse-temurin:22-jdk AS build
WORKDIR /workspace
COPY . .
RUN ./mvnw -pl smartlab-api -am clean package -DskipTests

FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /workspace/smartlab-api/target/smartlab-api-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

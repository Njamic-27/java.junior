# Builds and runs the application without a local Java installation:
#   docker build -t restaurant-orders .
#   docker run --rm -p 8080:8080 restaurant-orders

# Build stage: the Maven Wrapper compiles the application into an executable jar.
# Tests are not run here; they run with ./mvnw verify and on every pull request.
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw
# Dependencies are downloaded in their own layer, so a code change does not download them again.
RUN ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests

# Run stage: only the Java runtime and the jar, started as an unprivileged user.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /workspace/target/junior-*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

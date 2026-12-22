# ---------- Stage 1: build ----------
FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && ./mvnw -B -DskipTests package

# ---------- Stage 2: runtime ----------
FROM eclipse-temurin:25-jre-noble
WORKDIR /app

RUN useradd --system --create-home appuser
USER appuser

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
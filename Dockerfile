# ---------- Etapa 1: compilacion ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Se copian primero las dependencias para aprovechar la cache de capas de Docker.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etapa 2: imagen de ejecucion ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios
RUN addgroup -S app && adduser -S app -G app

COPY --from=build /app/target/lacafetalera-api.jar app.jar
USER app

# Ajustado para planes gratuitos con 512 MB de RAM (Render, Koyeb).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
ENV PORT=8080
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=120s --retries=3 \
  CMD wget -qO- "http://localhost:${PORT}/actuator/health" || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

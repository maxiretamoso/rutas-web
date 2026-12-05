FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY server ./server
COPY client ./client
RUN mvn -B -ntp package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system rutas && useradd --system --gid rutas rutas
COPY --from=build /build/target/rutas-web-1.0.0.jar /app/rutas.jar
USER rutas
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=55 -XX:+ExitOnOutOfMemoryError"
ENV RUTAS_COOKIE_SEGURA=true
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/rutas.jar"]

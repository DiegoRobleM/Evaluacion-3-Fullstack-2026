# ============================================================
#  Dockerfile multi-etapa para el microservicio Notificaciones
#  Etapa 1: compila el proyecto con Maven + JDK 21
#  Etapa 2: copia solo el .jar ya compilado a una imagen liviana con el JRE
# ============================================================

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Se copia primero el pom.xml para que Docker cachee las dependencias
# y no las vuelva a descargar si solo cambia el codigo fuente.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/Notificaciones-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8089

ENTRYPOINT ["java", "-jar", "app.jar"]

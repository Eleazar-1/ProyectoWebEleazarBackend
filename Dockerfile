# ======================================================================
# Stage 1: BUILD — compila el proyecto y genera el .jar ejecutable
# ======================================================================
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# 1) Copiamos SOLO los ficheros de Maven primero.
#    Así Docker cachea la descarga de dependencias y no la repite
#    mientras no cambie el pom.xml (builds mucho más rápidos).
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

# 2) Copiamos el código fuente y empaquetamos el jar.
#    -DskipTests: los tests necesitan BD; se ejecutan en CI, no al construir la imagen.
COPY src/ src/
RUN ./mvnw -q clean package -DskipTests

# ======================================================================
# Stage 2: RUNTIME — imagen final, ligera, solo con el JRE y el jar
# ======================================================================
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app

# Usuario sin privilegios (buena práctica de seguridad: no ejecutar como root)
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

# Copiamos únicamente el artefacto construido desde la etapa de build
COPY --from=build /app/target/*.jar app.jar

# Puerto en el que escucha la app (coincide con server.port de application.yml)
EXPOSE 8085

# Arranque de la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]

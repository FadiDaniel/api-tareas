# ETAPA 1: Compilación
# Imagen de Maven con Java 21 para compilar el código
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copia el pom.xml y descarga las dependencias
COPY pom.xml .
RUN mvn dependency:go-offline

# Copia el código fuente y compila el JAR. Ejecutará los test unitarios durante el Bauild  # -DskipTests en RUN para omitir tests
COPY src ./src
RUN mvn clean package

# ETAPA 2: Ejecución
# Cambia a una imagen que no tiene Maven ni código fuente, solo lo mínimo para ejecutar Java. Esto reduce el tamaño de la imagen.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copia solo el archivo JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Expone el puerto definido en el .yaml (8080)
EXPOSE 8080

# Comando para iniciar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
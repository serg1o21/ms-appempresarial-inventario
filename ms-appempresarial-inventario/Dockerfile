# Usamos una imagen base con java 17
FROM openjdk:17-jdk-slim
ARG JAR_FILE=target/ms-appempresarial-inventario-0.0.1.jar
COPY ${JAR_FILE} app-ms-appempresarial-inventario.jar
EXPOSE 8080
ENTRYPOINT [ "java", "-jar", "app-ms-appempresarial-inventario.jar"]
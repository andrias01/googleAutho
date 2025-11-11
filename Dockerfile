# Imagen base con Java 17 (Amazon Corretto es liviana y segura)
FROM amazoncorretto:17-alpine-jdk

# Establecer directorio de trabajo
WORKDIR /app

# Copiar el archivo WAR compilado
COPY target/demoGoogleLogin-0.0.1-SNAPSHOT.war app.war

# Exponer el puerto de Spring Boot
EXPOSE 8080

# Variables opcionales
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Comando de inicio
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.war"]

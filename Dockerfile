# Dockerfile para Notify Hub
# Empaqueta la librería compilada y ejemplos para ejecución fácil

FROM maven:3.9-eclipse-temurin-21 AS build

# Copiar código fuente
WORKDIR /app
COPY pom.xml .
COPY notify-hub-core/pom.xml notify-hub-core/
COPY notify-hub-email/pom.xml notify-hub-email/
COPY notify-hub-sms/pom.xml notify-hub-sms/
COPY notify-hub-push/pom.xml notify-hub-push/
COPY notify-hub-slack/pom.xml notify-hub-slack/
COPY notify-hub-examples/pom.xml notify-hub-examples/

# Descargar dependencias (caché de Maven)
RUN mvn dependency:go-offline -B

# Copiar código fuente completo
COPY notify-hub-core/src notify-hub-core/src
COPY notify-hub-email/src notify-hub-email/src
COPY notify-hub-sms/src notify-hub-sms/src
COPY notify-hub-push/src notify-hub-push/src
COPY notify-hub-slack/src notify-hub-slack/src
COPY notify-hub-examples/src notify-hub-examples/src

# Compilar y empaquetar
RUN mvn clean package -DskipTests

# Imagen final para ejecución
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Crear usuario no-root para seguridad
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copiar JARs compilados
COPY --from=build /app/notify-hub-examples/target/notify-hub-examples-1.0.0-fat.jar /app/app.jar

# Crear script helper para ejecutar diferentes ejemplos
RUN echo '#!/bin/sh' > /app/run-example.sh && \
    echo 'case "$1" in' >> /app/run-example.sh && \
    echo '  "")' >> /app/run-example.sh && \
    echo '    echo "Available examples:"' >> /app/run-example.sh && \
    echo '    echo "  - SimpleExample (default)"' >> /app/run-example.sh && \
    echo '    echo "  - AsyncExample"' >> /app/run-example.sh && \
    echo '    echo "  - EarlyValidationExample"' >> /app/run-example.sh && \
    echo '    echo "  - RetryExample"' >> /app/run-example.sh && \
    echo '    echo "  - StatusListenerExample"' >> /app/run-example.sh && \
    echo '    echo "  - TemplateExample"' >> /app/run-example.sh && \
    echo '    echo ""' >> /app/run-example.sh && \
    echo '    echo "Usage: docker run notify-hub [ExampleName]"' >> /app/run-example.sh && \
    echo '    java -jar /app/app.jar' >> /app/run-example.sh && \
    echo '    ;;' >> /app/run-example.sh && \
    echo '  *)' >> /app/run-example.sh && \
    echo '    java -cp /app/app.jar "com.notifyhub.examples.$1"' >> /app/run-example.sh && \
    echo '    ;;' >> /app/run-example.sh && \
    echo 'esac' >> /app/run-example.sh && \
    chmod +x /app/run-example.sh

# Cambiar ownership al usuario no-root
RUN chown -R appuser:appgroup /app

# Cambiar a usuario no-root
USER appuser

# Ejecutar SimpleExample por defecto
ENTRYPOINT ["/app/run-example.sh"]

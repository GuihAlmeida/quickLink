FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

# Copia os arquivos necessários para o Maven
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

RUN chmod +x mvnw

# Baixa as dependências
RUN ./mvnw dependency:go-offline -DskipTests

# Copia o código e gera o JAR
COPY src ./src

RUN ./mvnw clean package -DskipTests \
    && cp target/*.jar app.jar

# Cria usuário e diretório para persistência do H2
RUN adduser \
    --disabled-password \
    --gecos "" \
    --home "/nonexistent" \
    --shell "/sbin/nologin" \
    --no-create-home \
    --uid 10001 \
    appuser \
    && mkdir -p /app/data \
    && chown -R appuser:appuser /app

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

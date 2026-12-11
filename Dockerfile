# Stage 1: Build the JAR with Maven (picks up your latest application.properties)
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run on a slim JRE image
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN mkdir -p logs

EXPOSE 8088

COPY --from=build /app/target/paymentservice-0.0.1-SNAPSHOT.jar paymentservice-0.0.1-SNAPSHOT.jar

# Pass the active Spring profile (default, dev, or qa) at runtime
ARG SPRING_PROFILES_ACTIVE=default
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE}

ENTRYPOINT ["sh", "-c", "java -Xmx350m -Xms128m -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} -jar paymentservice-0.0.1-SNAPSHOT.jar"]
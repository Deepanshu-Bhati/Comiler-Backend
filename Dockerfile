# ------------ Stage 1: Build the app ------------
    FROM maven:3.9.6-eclipse-temurin-17 AS builder

    WORKDIR /app
    
    # Copy Maven files first (better caching)
    COPY pom.xml .
    COPY src ./src
    
    # Package application
    RUN mvn clean package -DskipTests
    
    
    # ------------ Stage 2: Run the app ------------
    FROM eclipse-temurin:17-jdk-alpine
    
    WORKDIR /app
    
    # Copy fat jar from build stage
    COPY --from=builder /app/target/*.jar app.jar
    
    EXPOSE 8080
    
    ENTRYPOINT ["java","-jar","app.jar"]
    
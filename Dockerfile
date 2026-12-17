# Stage 1: Build Maven project
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Stage 2: Get Mailpit
FROM axllent/mailpit:v1.35.1 AS mailpit

# Stage 3: Run WAR on Tomcat
FROM tomcat:10.1-jdk21-temurin

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/createWeb.war /usr/local/tomcat/webapps/ROOT.war

# Copy Mailpit
COPY --from=mailpit /mailpit /usr/local/bin/mailpit

EXPOSE 8080

# Start Mailpit and Tomcat
CMD ["sh", "-c", "mailpit --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025 & exec catalina.sh run"]
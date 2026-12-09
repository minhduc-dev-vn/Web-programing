# Stage 1: Build WAR with Maven (Java 21 LTS)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache Maven dependencies first
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build WAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run on Tomcat 11 (supports Jakarta Servlet 6.1)
FROM tomcat:11-jdk21-temurin

# Remove default webapps and deploy as ROOT.war (served at "/")
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

# Bind Tomcat HTTP Connector port dynamically via system property http.port
RUN sed -i 's/port="8080"/port="${http.port}"/' /usr/local/tomcat/conf/server.xml

# Default port (Render overrides this via PORT environment variable)
ENV PORT=8080
EXPOSE 8080

# Start Tomcat using Render's PORT env var
CMD ["sh", "-c", "export CATALINA_OPTS=\"${CATALINA_OPTS} -Dhttp.port=${PORT:-8080}\" && exec catalina.sh run"]

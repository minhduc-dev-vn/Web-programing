# Stage 1: Build Maven project
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Stage 2: Mailpit
FROM axllent/mailpit:v1.35.1 AS mailpit

# Stage 3: Tomcat
FROM tomcat:10.1-jdk21-temurin

RUN apt-get update && apt-get install -y nginx \
    && rm -rf /var/lib/apt/lists/* \
    && rm -f /etc/nginx/sites-enabled/default

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/createWeb.war /usr/local/tomcat/webapps/ROOT.war

COPY --from=mailpit /mailpit /usr/local/bin/mailpit

COPY nginx.conf /etc/nginx/conf.d/app.conf

EXPOSE 10000

CMD ["sh", "-c", "set -e; test -s /etc/secrets/mailpit.auth; mailpit --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025 --webroot /mailpit/ --ui-auth-file /etc/secrets/mailpit.auth & nginx; exec catalina.sh run"]
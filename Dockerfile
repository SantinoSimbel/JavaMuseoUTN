# COMPILAR EL PROYECTO CON MAVEN
FROM maven:3.9.13-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# EJECUTAR CON TOMCAT 9
FROM tomcat:9.0.124-jre21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/JavaMuseoUTN.war \
    /usr/local/tomcat/webapps/JavaMuseoUTN.war
EXPOSE 8080


CMD ["catalina.sh", "run"]

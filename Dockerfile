FROM maven:3.10.3-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package

FROM tomcat:11.0.30-jre25-temurin-noble
# Read DB_* in docker/ROOT.xml from the environment
ENV CATALINA_OPTS="-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"
RUN useradd --system --no-create-home tomcat \
 && mkdir -p conf/Catalina/localhost \
 && chown -R tomcat logs temp work webapps
COPY docker/ROOT.xml conf/Catalina/localhost/ROOT.xml
COPY --from=build /app/target/javatodoapp.war /opt/javatodoapp.war
USER tomcat
EXPOSE 8080

FROM eclipse-temurin:25-jre
WORKDIR /opt/app
COPY target/wallet-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
CMD ["java","-jar","/opt/app/app.jar"]

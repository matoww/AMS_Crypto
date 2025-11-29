FROM eclipse-temurin:21-jdk-alpine-3.22

WORKDIR /app

COPY serveur/target/serveur-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java","-jar","app.jar"]
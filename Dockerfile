FROM maven:3.9-eclipse-temurin-17
RUN mkdir -p /home/app
COPY ./target/my-app-*.jar /home/app/app.jar
WORKDIR /home/app
CMD ["java", "-jar", "app.jar"]

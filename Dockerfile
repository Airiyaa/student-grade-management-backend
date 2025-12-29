FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/sgm-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

ENTRYPOINT ["java", "-jar", "app.jar"]

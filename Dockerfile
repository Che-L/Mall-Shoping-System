# 构建：docker build -t mall-demo:latest .
# 运行：配合 docker-compose（见 compose 中 app 服务）

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package \
    && mv /app/target/Mall-demo-*.jar /app/app.jar

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -g 1000 spring && adduser -u 1000 -G spring -h /app -D spring
COPY --from=build /app/app.jar app.jar
USER spring:spring
EXPOSE 8080
# 与 compose 内服务名一致；本机连映射端口时请覆盖为 docker：-e SPRING_PROFILES_ACTIVE=docker
ENV SPRING_PROFILES_ACTIVE=compose
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

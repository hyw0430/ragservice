# 多阶段构建：在镜像内完成 Maven 打包，无需本机安装 mvn
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
COPY rag-app/pom.xml rag-app/
COPY rag-module-common/pom.xml rag-module-common/
COPY rag-module-milvus/pom.xml rag-module-milvus/
COPY rag-module-ollama/pom.xml rag-module-ollama/
COPY rag-module-chat-memory-jpa/pom.xml rag-module-chat-memory-jpa/

COPY rag-module-common rag-module-common
COPY rag-module-milvus rag-module-milvus
COPY rag-module-ollama rag-module-ollama
COPY rag-module-chat-memory-jpa rag-module-chat-memory-jpa
COPY rag-app rag-app

RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/rag-app/target/rag-app-*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

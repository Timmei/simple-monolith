# ---------- 构建阶段：编译打包 ----------
# 国内网络直连 Docker Hub 超时，使用 DaoCloud 代理源；网络通畅时可换回 maven:3.9-eclipse-temurin-17
FROM docker.m.daocloud.io/library/maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
# 先只拷 pom.xml 预下载依赖，命中 Docker 层缓存后改代码不会重复下依赖
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- 运行阶段：仅保留 JRE + jar ----------
FROM docker.m.daocloud.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /build/target/simple-monolith-0.0.1.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Shanghai", "-jar", "app.jar"]

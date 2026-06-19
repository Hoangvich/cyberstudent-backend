# Sử dụng image Maven có sẵn JDK 17 để build code
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
# Copy file pom.xml và source code vào container
COPY pom.xml .
COPY src ./src
# Chạy lệnh build ra file .jar (bỏ qua chạy Test để build nhanh hơn)
RUN mvn clean package -DskipTests

# Sang giai đoạn chạy app, chỉ cần image JRE 17 cho nhẹ
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copy file .jar từ bước build sang
COPY --from=build /app/target/*.jar app.jar
# Mở cổng 8080
EXPOSE 8080
# Lệnh khởi động Spring Boot
ENTRYPOINT ["java", "-Xmx300m", "-jar", "app.jar"]

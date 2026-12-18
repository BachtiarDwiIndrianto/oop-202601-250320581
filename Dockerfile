# Integrasi minggu 14: bangun modul api beserta dependensi core, lalu jalankan jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Salin deskripsi proyek lebih dulu agar lapisan dependensi dapat di-cache.
COPY pom.xml ./
COPY core/pom.xml core/
COPY api/pom.xml api/
RUN mvn -B -ntp -DskipTests -pl api -am dependency:go-offline

COPY core/src core/src
COPY api/src api/src
RUN mvn -B -ntp -DskipTests -pl api -am package

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY --from=build /workspace/api/target/asetpinjam-api-*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

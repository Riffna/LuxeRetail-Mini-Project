
FROM eclipse-temurin:17-jdk

# Update vulnerable Ubuntu security packages
RUN apt-get update && \
    apt-get install -y --only-upgrade \
    libc-bin \
    libc6 \
    libc-gconv-modules-extra \
    locales && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

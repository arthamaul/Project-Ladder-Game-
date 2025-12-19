FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY src/ ./src/

RUN mkdir -p out && \
    cd src && \
    javac -d ../out Main.java model/*.java ui/*.java audio/*.java util/*.java

WORKDIR /app/out

ENV DISPLAY=:0

CMD ["java", "Main"]

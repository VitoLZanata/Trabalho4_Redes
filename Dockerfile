# imagem com o JDK 21
FROM eclipse-temurin:21-jdk

WORKDIR /app

# copia o código e compila dentro da imagem
COPY Main.java .
RUN javac Main.java

CMD ["java", "Main"]
# Calculadora de Endereços IPv4

Projeto desenvolvido em Java 21 para realizar cálculos de endereçamento IPv4 a partir de um endereço IP e uma máscara de rede.

A aplicação aceita máscaras nos formatos de prefixo CIDR (por exemplo, `/24`) ou decimal (por exemplo, `255.255.255.0`), realizando os cálculos necessários para identificar as informações da rede.

## Funcionalidades

- Leitura e validação de endereços IPv4.
- Leitura de máscaras de rede nos formatos CIDR e decimal.
- Conversão do endereço IP para binário.
- Conversão da máscara de rede para binário e decimal.
- Cálculo do endereço da rede.
- Cálculo do endereço de broadcast.
- Cálculo da quantidade de hosts disponíveis.
- Identificação da faixa de endereços dos hosts.
- Validação das máscaras de rede, incluindo a continuidade dos bits.
- Tratamento especial para máscaras `/31` e `/32`.

## Tecnologias utilizadas

- Java 21
- Docker
- Docker Hub

## Execução local

É necessário ter o JDK 21 instalado.

1. Clone este repositório:

```bash
git clone https://github.com/VitoLZanata/Trabalho4_Redes.git
```

2. Entre na pasta do projeto:

```bash
cd Trabalho4_Redes
```

3. Compile o programa:

```bash
javac Main.java
```

4. Execute:

```bash
java Main
```

## Execução com Docker

É necessário ter o Docker instalado e em execução.

### Construindo a imagem localmente

1. Na pasta do projeto, construa a imagem:

```bash
docker build -t calculadora-ip .
```

2. Execute o container:

```bash
docker run -it --rm calculadora-ip
```

O parâmetro `-it` permite interagir com o programa pelo terminal, enquanto `--rm` remove o container após sua execução.

### Utilizando a imagem do Docker Hub

A imagem também está disponível publicamente no Docker Hub.

**Repositório:** [zanatavito/calculadora-ip](https://hub.docker.com/r/zanatavito/calculadora-ip)

Para baixar a imagem:

```bash
docker pull zanatavito/calculadora-ip:1.0
```

Para executar o programa:

```bash
docker run -it --rm zanatavito/calculadora-ip:1.0
```

Não é necessário clonar o código-fonte ou compilar o programa para utilizar a imagem publicada.

## Exemplo de utilização

**Entrada:**

```text
Digite o IP: 192.168.1.10
Digite a máscara de rede: /24
```

**Saída esperada:**

```text
Endereço IP (binário)    : 11000000.10101000.00000001.00001010
Máscara (prefixo)        : /24
Máscara (decimal)        : 255.255.255.0
Máscara (binário)        : 11111111.11111111.11111111.00000000
Endereço da rede         : 192.168.1.0
Endereço de broadcast    : 192.168.1.255
Quantidade de hosts      : 254
Faixa de hosts           : 192.168.1.1 a 192.168.1.254
```

## Estrutura do projeto

```text
Trabalho4_Redes/
├── Main.java
├── Dockerfile
├── .gitignore
├── LICENSE
└── README.md
```

## Observações

Este projeto foi desenvolvido como atividade acadêmica, com o objetivo de aplicar conceitos de endereçamento IPv4, máscaras de sub-rede, conversão binária e cálculos de redes.

O código-fonte e o Dockerfile estão disponíveis neste repositório do GitHub, enquanto a imagem compilada pode ser obtida pelo Docker Hub.
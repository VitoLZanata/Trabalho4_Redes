import java.util.Scanner;

public class Main {
    final static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Solicita e valida o endereço IP informado pelo usuário
        String ipOriginal = lerIp();

        // Recebe a máscara em prefixo ou decimal
        String mascaraOriginal = lerMascara();

        int prefixo;
        String mascaraBinaria;
        String mascaraDecimal;

        // Verifica qual formato de máscara foi digitado
        if (mascaraOriginal.startsWith("/")) {

            prefixo = Integer.parseInt(mascaraOriginal.substring(1));

            mascaraBinaria = gerarMascaraBinaria("", prefixo);

            mascaraDecimal = gerarMascaraDecimal(mascaraBinaria);

        } else {

            mascaraDecimal = mascaraOriginal;

            prefixo = converterMascaraParaPrefixo(mascaraDecimal);

            mascaraBinaria = gerarMascaraBinaria("", prefixo);
        }

        // Converte o IP para binário
        String[] partes = ipOriginal.trim().split("\\.");
        int[] numeros = new int[4];

        String ipBinario = gerarIPBinario(numeros, partes);

        // Calcula o endereço de rede
        String enderecoRedeBinario = gerarEnderecoRede(
                mascaraBinaria, ipBinario);

        String enderecoRedeDecimal = gerarMascaraDecimal(
                enderecoRedeBinario);

        enderecoRedeDecimal = enderecoRedeDecimal.trim();

        // Calcula o broadcast
        String broadcast = gerarBroadCast(
                enderecoRedeBinario, mascaraBinaria);

        // Calcula a quantidade de hosts
        long qtdHost = calcularqtdHost(prefixo);

        // Calcula a faixa de hosts
        String[] faixaHost = verFaixa(
                enderecoRedeDecimal, broadcast, prefixo);

        // Exibe os resultados
        System.out.println();
        System.out.println("Endereço IP (binário)    : " + ipBinario);
        System.out.println("Máscara (prefixo)        : /" + prefixo);
        System.out.println("Máscara (decimal)        : " + mascaraDecimal);
        System.out.println("Máscara (binário)        : " + mascaraBinaria);

        if (prefixo == 31 || prefixo == 32) {

            System.out.println("Endereço da rede         : não há");
            System.out.println("Endereço de broadcast    : não há");

        } else {

            System.out.println("Endereço da rede         : " + enderecoRedeDecimal);
            System.out.println("Endereço de broadcast    : " + broadcast);
        }

        System.out.println("Quantidade de hosts      : " + qtdHost);

        System.out.printf("Faixa de hosts           : %s a %s\n",
                faixaHost[0], faixaHost[1]);
    }

    // Calcula a quantidade de endereços disponíveis para hosts
    // de acordo com o prefixo da máscara
    public static long calcularqtdHost(int mascaraOriginal) {
        long qtdHost;

        // No prefixo /31, os dois endereços são considerados utilizáveis
        if (mascaraOriginal == 31) {
            return 2;
        }

        // No prefixo /32, existe apenas um endereço disponível
        if (mascaraOriginal == 32) {
            return 1;
        }

        // Calcula a quantidade de hosts retirando os endereços de rede e broadcast
        qtdHost = (long) Math.pow(2, 32 - mascaraOriginal) - 2;

        return qtdHost;
    }

    // Converte uma máscara decimal para o prefixo CIDR,
    // contando a quantidade de bits 1 na representação binária
    public static int converterMascaraParaPrefixo(String mascaraDecimal) {

        // Separa a máscara nos quatro octetos
        String[] partes = mascaraDecimal.trim().split("\\.");

        int prefixo = 0;

        // Percorre os quatro octetos da máscara
        for (int i = 0; i < 4; i++) {

            // Converte o octeto atual para inteiro
            int numero = Integer.parseInt(partes[i]);

            // Transforma o octeto em binário com oito bits
            String binario = String.format("%8s",
                    Integer.toBinaryString(numero)).replace(' ', '0');

            // Analisa individualmente os bits do octeto
            for (int j = 0; j < 8; j++) {

                // Incrementa o prefixo sempre que encontra um bit 1
                if (binario.charAt(j) == '1') {
                    prefixo++;
                }
            }
        }

        return prefixo;
    }

    // Calcula o endereço de broadcast utilizando o endereço de rede
    // e a máscara binária
    public static String gerarBroadCast(String enderecoRede, String mascaraBinaria) {
        String broadcast = " ";
        // Percorre as posições dos endereços binários, incluindo os separadores
        for (int i = 0; i < 35; i++) {
            // Mantém os pontos que separam os octetos
            if (mascaraBinaria.charAt(i) == '.') {
                broadcast += ".";
            // Mantém os bits da rede e transforma os bits da parte de host em 1
            } else if (enderecoRede.charAt(i) == '1' || mascaraBinaria.charAt(i) == '0') {
                broadcast += "1";
            } else {
                broadcast += "0";
            }
        }
        
        // Remove espaços iniciais antes de converter o resultado
        broadcast = broadcast.trim();

        // Converte o endereço de broadcast de binário para decimal
        broadcast = gerarMascaraDecimal(broadcast);

        broadcast = broadcast.trim();

        return broadcast;
    }

    // Calcula o endereço de rede por meio da operação lógica AND
    // entre o endereço IP e a máscara binária
    public static String gerarEnderecoRede(String mascaraBinaria, String ipBinario) {
        String enderecoRede = " ";

        // Percorre as posições do IP e da máscara, incluindo os separadores
        for (int i = 0; i < 35; i++) {
            // Mantém os pontos que separam os octetos.
            if (mascaraBinaria.charAt(i) == '.') {
                enderecoRede += ".";
            // O resultado será 1 somente quando os dois bits forem 1
            } else if (mascaraBinaria.charAt(i) == ipBinario.charAt(i) && mascaraBinaria.charAt(i) == '1') {
                enderecoRede += "1";
            } else {
                // Nos demais casos, o resultado da operação AND é 0
                enderecoRede += "0";
            }
        }

        enderecoRede = enderecoRede.trim();

        return enderecoRede;
    }

    // Converte uma sequência binária de quatro octetos para o formato decimal
    public static String gerarMascaraDecimal(String mascaraBinaria) {
        // Armazena os valores decimais dos quatro octetos.
        int[] numeros2 = new int[4];
        String mascaraDecimal = " ";

        // Separa a máscara binária em quatro partes
        String[] partes2 = mascaraBinaria.trim().split("\\.");

        // Converte cada octeto da base 2 para a base 10
        for (int i = 0; i < 4; i++) {
            numeros2[i] = Integer.parseInt(partes2[i], 2);
            // Acrescenta o valor convertido à máscara decimal
            mascaraDecimal += numeros2[i];
            if (i != 3) {
                mascaraDecimal += ".";
            }
        }

        mascaraDecimal = mascaraDecimal.trim();
        return mascaraDecimal;
    }

    // Gera a máscara binária a partir da quantidade de bits 1 do prefixo CIDR
    public static String gerarMascaraBinaria(String mascaraBinaria, int mascaraOriginal) {
        // Conta quantos bits já foram adicionados à máscara
        int contador = 0;

        // Percorre as 35 posições da máscara, incluindo os três pontos separadores
        for (int i = 0; i < 35; i++) {

            // Insere os pontos para separar os quatro octetos
            if (i == 8 || i == 17 || i == 26) {
                mascaraBinaria += ".";
            // Enquanto não atingir a quantidade de bits do prefixo, adiciona bits 1
            } else if (contador < mascaraOriginal) {
                mascaraBinaria += "1";
                contador++;
            // Após completar os bits 1, preenche o restante com bits 0
            } else {
                mascaraBinaria += "0";
                contador++;
            }
        }

        return mascaraBinaria.trim();
    }

    // Converte os quatro octetos do endereço IP para representação binária
    public static String gerarIPBinario(int[] numeros, String[] partes) {
        // Converte cada octeto recebido em texto para um número inteiro
        for (int i = 0; i < partes.length; i++) {
            numeros[i] = Integer.parseInt(partes[i]);
        }

        // Armazena a representação binária completa do endereço IP
        String ipBinario = " ";
        // Converte cada octeto para binário com oito bits,
        // mantendo os pontos como separadores
        for (int i = 0; i < numeros.length; i++) {
            if (i != 3) {
                ipBinario += String.format("%8s", Integer.toBinaryString(numeros[i])).replace(' ', '0') + ".";
            } else {
                ipBinario += String.format("%8s", Integer.toBinaryString(numeros[i])).replace(' ', '0');
            }

        }

        ipBinario = ipBinario.trim();

        return ipBinario;
    }

    // Lê e valida um endereço IPv4, solicitando novamente caso seja inválido
    public static String lerIp() {

        System.out.print("Digite o IP: ");
        String ipOriginal = sc.next();

        // Repete a validação enquanto o endereço informado não for válido
        while (true) {

            String[] partes = ipOriginal.trim().split("\\.", -1);

            // Verifica se o endereço possui exatamente quatro octetos
            if (partes.length == 4) {

                // Considera o endereço válido inicialmente, até encontrar algum erro
                boolean valido = true;

                for (int i = 0; i < 4; i++) {

                    // Verifica se contém somente números
                    if (!partes[i].matches("\\d+")) {
                        valido = false;
                        break;
                    }

                    // Converte o octeto para inteiro para permitir a verificação do intervalo
                    int numero = Integer.parseInt(partes[i]);

                    // Verifica o intervalo do octeto
                    if (numero < 0 || numero > 255) {
                        valido = false;
                        break;
                    }
                }

                if (valido) {
                    return ipOriginal;
                }
            }

            System.out.println("IP inválido! Digite um endereço válido (W.X.Y.Z).");
            System.out.print("Digite novamente: ");
            ipOriginal = sc.next();
        }
    }

    // Lê e valida a máscara de rede, aceitando os formatos CIDR e decimal
    public static String lerMascara() {

        System.out.print("Digite a máscara de rede: ");
        String mascara = sc.next();

        // Repete a leitura até que seja informada uma máscara válida
        while (true) {

            // Verifica se é um prefixo
            if (mascara.matches("/?\\d+")) {

                try {

                    // Tenta converter o prefixo informado para inteiro
                    int prefixo = Integer.parseInt(mascara.replace("/", ""));

                    // Aceita somente prefixos entre 0 e 32.
                    if (prefixo >= 0 && prefixo <= 32) {
                        return "/" + prefixo;
                    }

                } catch (NumberFormatException e) {
                    // Prefixo muito grande
                }
            }

            // Verifica se é uma máscara decimal
            else if (validarMascaraDecimal(mascara)) {
                return mascara;
            }

            System.out.println("Máscara inválida!");
            System.out.print("Digite novamente: ");
            mascara = sc.next();
        }
    }

    // Verifica se a máscara decimal possui quatro octetos válidos
    // e se os bits 1 aparecem antes dos bits 0
    public static boolean validarMascaraDecimal(String mascaraDecimal) {

        // Separa a máscara em seus quatro octetos.
        String[] partes = mascaraDecimal.split("\\.", -1);

        // Uma máscara IPv4 precisa possuir exatamente quatro octetos
        if (partes.length != 4) {
            return false;
        }

        // Indica se a sequência de bits 0 já começou
        int encontrouZero = 0;

        for (int i = 0; i < 4; i++) {

            // Verifica se o octeto contém somente caracteres numéricos
            if (!partes[i].matches("\\d+")) {
                return false;
            }

            // Converte o octeto de texto para inteiro.
            int numero = Integer.parseInt(partes[i]);

            // Verifica se o valor do octeto está entre 0 e 255
            if (numero < 0 || numero > 255) {
                return false;
            }

            // Converte o octeto para binário, completando com zeros à esquerda
            // para garantir que ele tenha oito bits
            String binario = String.format("%8s",
                    Integer.toBinaryString(numero)).replace(' ', '0');

            // Percorre individualmente os oito bits do octeto
            for (int j = 0; j < 8; j++) {

                // Quando encontra um zero, registra que a sequência de zeros começou
                if (binario.charAt(j) == '0') {
                    encontrouZero = 1;
                    // Se encontrar um bit 1 depois de um zero, a máscara é inválida,
                    // pois os bits 1 precisam ser consecutivos no início da máscara
                } else if (encontrouZero == 1) {
                    return false;
                }
            }
        }

        return true;
    }

    // Converte uma máscara em prefixo CIDR para o formato decimal.
    public static String converterPrefixoParaDecimal(int prefixo) {

        // Gera a representação binária da máscara a partir da quantidade de bits 1.
        String mascaraBinaria = gerarMascaraBinaria("", prefixo);

        // Converte a máscara binária para o formato decimal.
        String mascaraDecimal = gerarMascaraDecimal(mascaraBinaria);

        return mascaraDecimal;
    }

    // Calcula o primeiro e o último endereço disponível para os hosts da rede.
    public static String[] verFaixa(String redeDecimal, String broadcastDecimal, int mascaraOriginal) {

        // Separa os endereços de rede e broadcast em seus quatro octetos
        String[] minimo = redeDecimal.split("\\.");
        String[] maximo = broadcastDecimal.split("\\.");

        long enderecoInicial = 0;
        long enderecoFinal = 0;

        // Converte os endereços para valores numéricos, considerando a base 256.
        // Cada novo octeto é acrescentado ao valor anterior
        for (int i = 0; i < 4; i++) {
            enderecoInicial = enderecoInicial * 256 + Integer.parseInt(minimo[i]);
            enderecoFinal = enderecoFinal * 256 + Integer.parseInt(maximo[i]);
        }

        // Desconsidera os endereços de rede e broadcast,
        // exceto nos prefixos /31 e /32, que possuem regras especiais
        if (mascaraOriginal != 31 && mascaraOriginal != 32) {
            enderecoInicial++;
            enderecoFinal--;
        }

        String faixaBaixa = "";
        String faixaAlta = "";

        // Recupera os quatro octetos dos endereços, começando pelo último.
        // O resto da divisão por 256 determina o octeto atual
        for (int i = 3; i >= 0; i--) {

            int octetoInicial = (int) (enderecoInicial % 256);
            int octetoFinal = (int) (enderecoFinal % 256);

            if (faixaBaixa.isEmpty()) {
                faixaBaixa = Integer.toString(octetoInicial);
                faixaAlta = Integer.toString(octetoFinal);
            } else {
                faixaBaixa = octetoInicial + "." + faixaBaixa;
                faixaAlta = octetoFinal + "." + faixaAlta;
            }

            // Remove o octeto já recuperado para processar o próximo
            enderecoInicial /= 256;
            enderecoFinal /= 256;
        }

        String[] faixaHost = { faixaBaixa, faixaAlta };

        return faixaHost;
    }

}
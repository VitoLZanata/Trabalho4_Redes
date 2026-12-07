import java.util.Scanner;

public class Main {
    final static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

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

    public static long calcularqtdHost(int mascaraOriginal) {
        long qtdHost;

        if (mascaraOriginal == 31) {
            return 2;
        }

        if (mascaraOriginal == 32) {
            return 1;
        }

        qtdHost = (long) Math.pow(2, 32 - mascaraOriginal) - 2;

        return qtdHost;
    }

    public static int converterMascaraParaPrefixo(String mascaraDecimal) {

        String[] partes = mascaraDecimal.trim().split("\\.");

        int prefixo = 0;

        for (int i = 0; i < 4; i++) {

            int numero = Integer.parseInt(partes[i]);

            String binario = String.format("%8s",
                    Integer.toBinaryString(numero)).replace(' ', '0');

            for (int j = 0; j < 8; j++) {

                if (binario.charAt(j) == '1') {
                    prefixo++;
                }
            }
        }

        return prefixo;
    }

    public static String gerarBroadCast(String enderecoRede, String mascaraBinaria) {
        String broadcast = " ";
        for (int i = 0; i < 35; i++) {
            if (mascaraBinaria.charAt(i) == '.') {
                broadcast += ".";
            } else if (enderecoRede.charAt(i) == '1' || mascaraBinaria.charAt(i) == '0') {
                broadcast += "1";
            } else {
                broadcast += "0";
            }
        }

        broadcast = broadcast.trim();

        broadcast = gerarMascaraDecimal(broadcast);

        broadcast = broadcast.trim();

        return broadcast;
    }

    public static String gerarEnderecoRede(String mascaraBinaria, String ipBinario) {
        String enderecoRede = " ";

        for (int i = 0; i < 35; i++) {
            if (mascaraBinaria.charAt(i) == '.') {
                enderecoRede += ".";
            } else if (mascaraBinaria.charAt(i) == ipBinario.charAt(i) && mascaraBinaria.charAt(i) == '1') {
                enderecoRede += "1";
            } else {
                enderecoRede += "0";
            }
        }

        enderecoRede = enderecoRede.trim();

        return enderecoRede;
    }

    public static String gerarMascaraDecimal(String mascaraBinaria) {
        int[] numeros2 = new int[4];
        String mascaraDecimal = " ";

        String[] partes2 = mascaraBinaria.trim().split("\\.");

        for (int i = 0; i < 4; i++) {
            numeros2[i] = Integer.parseInt(partes2[i], 2);
            mascaraDecimal += numeros2[i];
            if (i != 3) {
                mascaraDecimal += ".";
            }
        }

        mascaraDecimal = mascaraDecimal.trim();
        return mascaraDecimal;
    }

    public static String gerarMascaraBinaria(String mascaraBinaria, int mascaraOriginal) {

        int contador = 0;

        for (int i = 0; i < 35; i++) {

            if (i == 8 || i == 17 || i == 26) {
                mascaraBinaria += ".";
            } else if (contador < mascaraOriginal) {
                mascaraBinaria += "1";
                contador++;
            } else {
                mascaraBinaria += "0";
                contador++;
            }
        }

        return mascaraBinaria.trim();
    }

    public static String gerarIPBinario(int[] numeros, String[] partes) {
        for (int i = 0; i < partes.length; i++) {
            numeros[i] = Integer.parseInt(partes[i]);
        }

        String ipBinario = " ";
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

    public static String lerIp() {

        System.out.print("Digite o IP: ");
        String ipOriginal = sc.next();

        while (true) {

            String[] partes = ipOriginal.trim().split("\\.", -1);

            if (partes.length == 4) {

                boolean valido = true;

                for (int i = 0; i < 4; i++) {

                    // Verifica se contém somente números
                    if (!partes[i].matches("\\d+")) {
                        valido = false;
                        break;
                    }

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

    public static String lerMascara() {

        System.out.print("Digite a máscara de rede: ");
        String mascara = sc.next();

        while (true) {

            // Verifica se é um prefixo
            if (mascara.matches("/?\\d+")) {

                try {

                    int prefixo = Integer.parseInt(mascara.replace("/", ""));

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

    public static boolean validarMascaraDecimal(String mascaraDecimal) {

        String[] partes = mascaraDecimal.split("\\.", -1);

        if (partes.length != 4) {
            return false;
        }

        int encontrouZero = 0;

        for (int i = 0; i < 4; i++) {

            if (!partes[i].matches("\\d+")) {
                return false;
            }

            int numero = Integer.parseInt(partes[i]);

            if (numero < 0 || numero > 255) {
                return false;
            }

            String binario = String.format("%8s",
                    Integer.toBinaryString(numero)).replace(' ', '0');

            for (int j = 0; j < 8; j++) {

                if (binario.charAt(j) == '0') {
                    encontrouZero = 1;
                } else if (encontrouZero == 1) {
                    return false;
                }
            }
        }

        return true;
    }

    public static String converterPrefixoParaDecimal(int prefixo) {

        String mascaraBinaria = gerarMascaraBinaria("", prefixo);

        String mascaraDecimal = gerarMascaraDecimal(mascaraBinaria);

        return mascaraDecimal;
    }

    public static String[] verFaixa(String redeDecimal, String broadcastDecimal, int mascaraOriginal) {

        String[] minimo = redeDecimal.split("\\.");
        String[] maximo = broadcastDecimal.split("\\.");

        long enderecoInicial = 0;
        long enderecoFinal = 0;

        for (int i = 0; i < 4; i++) {
            enderecoInicial = enderecoInicial * 256 + Integer.parseInt(minimo[i]);
            enderecoFinal = enderecoFinal * 256 + Integer.parseInt(maximo[i]);
        }

        if (mascaraOriginal != 31 && mascaraOriginal != 32) {
            enderecoInicial++;
            enderecoFinal--;
        }

        String faixaBaixa = "";
        String faixaAlta = "";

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

            enderecoInicial /= 256;
            enderecoFinal /= 256;
        }

        String[] faixaHost = { faixaBaixa, faixaAlta };

        return faixaHost;
    }

}
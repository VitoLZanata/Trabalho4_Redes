import java.util.Scanner;

public class Main {
    final static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String ipOriginal = "oi";
        String mascaraBinaria = " ";
        String mascaraDecimal = " ";
        ipOriginal = lerIp();
        int mascaraOriginal = lerMascara();

        String[] partes = ipOriginal.trim().split("\\.");
        int[] numeros = new int[4];

        String ipBinario = gerarIPBinario(numeros, partes);

        System.out.print("Endereço IP (binário)    : ");
        System.out.println(ipBinario);
        System.out.print("Máscara (prefixo)        : /");
        System.out.println(mascaraOriginal);

        mascaraBinaria = gerarMascaraBinaria(mascaraBinaria, mascaraOriginal);
        mascaraDecimal = gerarMascaraDecimal(mascaraBinaria);
        System.out.println("Mascara Decimal: " + mascaraDecimal);
        System.out.println("Mascara Binária: " + mascaraBinaria);

        String enderecoRedeBinario = gerarEnderecoRede(mascaraBinaria, ipBinario);

        String enderecoRedeDecimal = gerarMascaraDecimal(enderecoRedeBinario);
        enderecoRedeDecimal = enderecoRedeDecimal.trim();

        System.out.println("Endereço de Rede: " + enderecoRedeDecimal);

        String broadcast = " ";
        broadcast = gerarBroadCast(enderecoRedeBinario, mascaraBinaria);
        System.out.println("Endereço de BroadCast: " + broadcast);

        double qtdHost = 0f;
        qtdHost = calcularqtdHost(mascaraOriginal);
        System.out.println("Quantidade de Hosts: " + qtdHost);

        String[] faixaHost = verFaixa(enderecoRedeDecimal, broadcast);

  
            System.out.printf("Faixa de hosts        : %s a %s\n", faixaHost[0], faixaHost[1]);

    }

    public static double calcularqtdHost(int mascaraOriginal) {

        double qtdHost;

        if (mascaraOriginal == 31) {
            return 2;
        }

        if (mascaraOriginal == 32) {
            return 1;
        }

        qtdHost = Math.pow(2, (32 - mascaraOriginal)) - 2;

        return qtdHost;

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

        for (int i = 0; i < 35; i++) {
            if (i == 8 || i == 17 || i == 26) {
                mascaraBinaria += ".";
            } else if (i < mascaraOriginal + 2) {
                mascaraBinaria += 1;
            } else {
                mascaraBinaria += 0;
            }
        }

        mascaraBinaria = mascaraBinaria.trim();

        return mascaraBinaria;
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
        System.out.printf("Digite o IP: ");
        String ipOriginal = sc.next();

        String[] partes = ipOriginal.trim().split("\\.");

        int[] numeros = new int[partes.length];

        while (numeros.length != 4) {
            System.out.println("Digite um IP válido (W.X.Y.Z)");
            ipOriginal = sc.next();
        }

        return ipOriginal;
    }

    public static int lerMascara() {
        System.out.print("Digite a máscara de rede: /");
        int mascaraOriginal = sc.nextInt();
        while (mascaraOriginal < 1 || mascaraOriginal > 32) {
            System.out.print("Digite uma máscara válida: /");
            mascaraOriginal = sc.nextInt();
        }

        return mascaraOriginal;
    }

 public static String[] verFaixa(String redeDecimal, String broadcastDecimal) {

        String[] minimo = redeDecimal.split("\\.");
        int x = Integer.parseInt(minimo[minimo.length - 1]) + 1;
        minimo[minimo.length - 1] = Integer.toString(x);

        String[] maximo = broadcastDecimal.split("\\.");
        int y = Integer.parseInt(maximo[maximo.length - 1]) - 1;
        maximo[maximo.length - 1] = Integer.toString(y);

        String faixaBaixa = String.join(".", minimo);
        String faixaAlta = String.join(".", maximo);

        String[] faixaHost = { faixaBaixa, faixaAlta };

        return faixaHost;

    }

}
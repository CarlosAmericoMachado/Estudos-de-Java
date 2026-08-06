import java.util.ArrayList;
import java.util.Scanner;

// =============================================================
//  Sistema de Monitoramento de Emissão de Gás — Java
// =============================================================

public class SistemaGas {

    // ── Estrutura de dados: representa um registro de emissão ──
    static class Emissao {
        int id;
        String regiao;
        double co2Toneladas;
        String data;
        String nivel; // Baixo, Médio, Alto, Crítico

        Emissao(int id, String regiao, double co2, String data, String nivel) {
            this.id           = id;
            this.regiao       = regiao;
            this.co2Toneladas = co2;
            this.data         = data;
            this.nivel        = nivel;
        }
    }

    // ── Lista global e contador de ID ──────────────────────────
    static ArrayList<Emissao> emissoes = new ArrayList<>();
    static int proximoId = 1;
    static Scanner sc = new Scanner(System.in);

    // ==========================================================
    // FUNÇÕES AUXILIARES
    // ==========================================================

    /** Imprime linha divisória */
    static void linha() {
        System.out.println("─".repeat(55));
    }

    /** Imprime título formatado */
    static void titulo(String t) {
        linha();
        System.out.println("  " + t);
        linha();
    }

    /** Pausa e aguarda Enter */
    static void pausar() {
        System.out.print("\n  [ Pressione Enter para continuar... ]");
        sc.nextLine();
    }

    /**
     * Determina o nível de emissão com base nas toneladas de CO2.
     *
     * @param co2 quantidade de CO2 em toneladas
     * @return String com o nível (Baixo, Médio, Alto, Crítico)
     */
    static String calcularNivel(double co2) {
        if (co2 < 100)       return "Baixo";
        else if (co2 < 500)  return "Médio";
        else if (co2 < 1000) return "Alto";
        else                 return "Crítico";
    }

    // ==========================================================
    // 1. REGISTRAR EMISSÃO
    // ==========================================================

    /**
     * Registra uma nova emissão de CO2 no sistema.
     * Calcula o nível automaticamente com base na quantidade.
     */
    static void registrarEmissao() {
        titulo("REGISTRAR EMISSÃO");

        System.out.print("  Região        : ");
        String regiao = sc.nextLine().trim();
        if (regiao.isEmpty()) { System.out.println("  ✗ Região não pode ser vazia."); return; }

        System.out.print("  Data (DD/MM/AAAA): ");
        String data = sc.nextLine().trim();

        double co2;
        try {
            System.out.print("  CO2 (toneladas): ");
            co2 = Double.parseDouble(sc.nextLine().trim());
            if (co2 <= 0) { System.out.println("  ✗ Valor deve ser maior que zero."); return; }
        } catch (NumberFormatException e) {
            System.out.println("  ✗ Valor inválido.");
            return;
        }

        String nivel = calcularNivel(co2);
        Emissao e = new Emissao(proximoId++, regiao, co2, data, nivel);
        emissoes.add(e);

        System.out.printf("  ✔ Emissão #%d registrada — %.2f t CO2 / Nível: %s%n",
                e.id, e.co2Toneladas, e.nivel);
    }

    // ==========================================================
    // 2. LISTAR EMISSÕES
    // ==========================================================

    /**
     * Lista todas as emissões registradas no sistema.
     */
    static void listarEmissoes() {
        titulo("EMISSÕES REGISTRADAS");

        if (emissoes.isEmpty()) {
            System.out.println("  Nenhuma emissão registrada.");
            return;
        }

        System.out.printf("  %-4s %-22s %-13s %-12s %s%n",
                "ID", "Região", "CO2 (ton)", "Data", "Nível");
        linha();

        for (Emissao e : emissoes) {
            System.out.printf("  [%2d] %-22s %12.2f   %-12s %s%n",
                    e.id, e.regiao, e.co2Toneladas, e.data, e.nivel);
        }
    }

    // ==========================================================
    // 3. BUSCAR POR REGIÃO
    // ==========================================================

    /**
     * Busca e exibe emissões filtradas pelo nome da região.
     */
    static void buscarPorRegiao() {
        titulo("BUSCAR POR REGIÃO");
        System.out.print("  Nome da região: ");
        String busca = sc.nextLine().trim().toLowerCase();

        boolean achou = false;
        for (Emissao e : emissoes) {
            if (e.regiao.toLowerCase().contains(busca)) {
                System.out.printf("  [%2d] %s — %.2f t CO2 (%s) em %s%n",
                        e.id, e.regiao, e.co2Toneladas, e.nivel, e.data);
                achou = true;
            }
        }
        if (!achou) System.out.println("  Nenhum resultado encontrado.");
    }

    // ==========================================================
    // 4. RELATÓRIO GERAL
    // ==========================================================

    /**
     * Gera um relatório com estatísticas gerais das emissões:
     * total de registros, CO2 total, média e maior emissão.
     */
    static void relatorio() {
        titulo("RELATÓRIO GERAL");

        if (emissoes.isEmpty()) {
            System.out.println("  Nenhum dado para exibir.");
            return;
        }

        double total = 0, maior = 0;
        String regiaoMaior = "";
        int criticos = 0;

        for (Emissao e : emissoes) {
            total += e.co2Toneladas;
            if (e.co2Toneladas > maior) {
                maior = e.co2Toneladas;
                regiaoMaior = e.regiao;
            }
            if (e.nivel.equals("Crítico")) criticos++;
        }

        double media = total / emissoes.size();

        System.out.printf("  %-28s: %d%n",       "Total de registros",   emissoes.size());
        System.out.printf("  %-28s: %.2f t%n",   "CO2 total emitido",    total);
        System.out.printf("  %-28s: %.2f t%n",   "Média por registro",   media);
        System.out.printf("  %-28s: %.2f t (%s)%n","Maior emissão",      maior, regiaoMaior);
        System.out.printf("  %-28s: %d%n",       "Alertas Críticos",     criticos);
    }

    // ==========================================================
    // MENU PRINCIPAL
    // ==========================================================

    /**
     * Exibe o menu principal e controla o fluxo do sistema.
     */
    static void menuPrincipal() {
        while (true) {
            titulo("Sistema de Monitoramento de Emissão de Gás");
            System.out.println("  1. Registrar emissão");
            System.out.println("  2. Listar emissões");
            System.out.println("  3. Buscar por região");
            System.out.println("  4. Relatório geral");
            System.out.println("  0. Sair");
            linha();
            System.out.print("  Opção: ");

            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> registrarEmissao();
                case "2" -> listarEmissoes();
                case "3" -> buscarPorRegiao();
                case "4" -> relatorio();
                case "0" -> {
                    linha();
                    System.out.println("  Encerrando o sistema. Até logo!");
                    linha();
                    return;
                }
                default -> System.out.println("  ✗ Opção inválida.");
            }
            pausar();
        }
    }

    // ==========================================================
    // PONTO DE ENTRADA
    // ==========================================================

    public static void main(String[] args) {
        menuPrincipal();
    }
}
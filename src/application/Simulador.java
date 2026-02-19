package application;

import java.io.File;
import java.io.FileNotFoundException;

public class Simulador {
    public static void main(String[] args) {
        String arquivoLabirinto = "labirinto.txt";

        File f = new File("");
        System.out.println("O Java está procurando arquivos em: " + f.getAbsolutePath());

        try {
            System.out.println("Carregando ambiente do arquivo: " + arquivoLabirinto);
            Ambiente ambiente = new Ambiente(arquivoLabirinto);
            ambiente.imprimirMapa();

            int totalComidas = ambiente.getTotalComidas();
            if (totalComidas == 0) {
                System.out.println("Aviso: O labirinto não contém nenhuma comida ('o').");
            }
            Agente agente = new Agente(ambiente, totalComidas);

            agente.resolver();

            System.out.println("\n--- Estado Final do Mapa ---");
            ambiente.imprimirMapa();

        } catch (FileNotFoundException e) {
            System.err.println("Erro: O arquivo '" + arquivoLabirinto + "' não foi encontrado.");
            System.err.println("Por favor, crie o arquivo no mesmo diretório do programa.");
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado durante a simulação.");
            e.printStackTrace();
        }
    }
}
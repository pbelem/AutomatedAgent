package application;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Ambiente {
    private char[][] mapa;
    private int agenteLinha;
    private int agenteColuna;
    private int totalComidas;

    public Ambiente(String caminhoArquivo) throws FileNotFoundException {
        carregarMapa(caminhoArquivo);
    }

    private void carregarMapa(String caminhoArquivo) throws FileNotFoundException {
        File arquivo = new File(caminhoArquivo);
        Scanner scanner = new Scanner(arquivo);
        List<String> linhas = new ArrayList<>();
        while (scanner.hasNextLine()) {
            linhas.add(scanner.nextLine());
        }
        scanner.close();

        int numLinhas = linhas.size();
        int numColunas = linhas.get(0).length();
        this.mapa = new char[numLinhas][numColunas];
        this.totalComidas = 0;

        for (int i = 0; i < numLinhas; i++) {
            for (int j = 0; j < numColunas; j++) {
                this.mapa[i][j] = linhas.get(i).charAt(j);
                if (this.mapa[i][j] == 'E') {
                    this.agenteLinha = i;
                    this.agenteColuna = j;
                } else if (this.mapa[i][j] == 'o') {
                    this.totalComidas++;
                }
            }
        }
    }

    public Ponto getPosicaoAgente() {
        return new Ponto(agenteLinha, agenteColuna);
    }

    public int getTotalComidas() {
        return totalComidas;
    }

    public char getTipoPosicao(int linha, int coluna) {
        if (linha < 0 || linha >= mapa.length || coluna < 0 || coluna >= mapa[0].length) {
            return 'X';
        }
        return mapa[linha][coluna];
    }

    public char[][] getVisaoSensor(char direcaoAgente) {
        char[][] visao = new char[3][3];
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                visao[i + 1][j + 1] = getTipoPosicao(agenteLinha + i, agenteColuna + j);
            }
        }
        visao[1][1] = direcaoAgente;
        return visao;
    }

    public boolean moverAgente(int novaLinha, int novaColuna) {
        char destino = getTipoPosicao(novaLinha, novaColuna);
        if (destino != 'X') {
            this.agenteLinha = novaLinha;
            this.agenteColuna = novaColuna;
            return true;
        }
        return false;
    }

    public void coletarComida(int linha, int coluna) {
        if (mapa[linha][coluna] == 'o') {
            mapa[linha][coluna] = '_';
        }
    }

    public void imprimirMapa() {
        System.out.println("\n--- Mapa Atual ---");
        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa[0].length; j++) {
                if (i == agenteLinha && j == agenteColuna) {
                    System.out.print('A');
                } else {
                    System.out.print(mapa[i][j]);
                }
            }
            System.out.println();
        }
    }
        
        public ContagemComidaSensor getContagemDeComidaEstrategica() {
            int centroLinha = this.agenteLinha;
            int centroColuna = this.agenteColuna;

            int contagemLinha = 0;
            int contagemColuna = 0;
            int contagemNOROESTE = 0;
            int contagemNORDESTE = 0;
            int contagemSUDOESTE = 0;
            int contagemSUDESTE = 0;

            for (int i = 0; i < mapa.length; i++) {
                for (int j = 0; j < mapa[0].length; j++) {
                    if (mapa[i][j] != 'o') {
                        continue;
                    }

                    if (i == centroLinha && j != centroColuna) {
                        contagemLinha++;
                    }
                    if (j == centroColuna && i != centroLinha) {
                        contagemColuna++;
                    }

                    if (i < centroLinha && j < centroColuna) {
                        contagemNOROESTE++;
                    } else if (i < centroLinha && j > centroColuna) {
                        contagemNORDESTE++;
                    } else if (i > centroLinha && j < centroColuna) {
                        contagemSUDOESTE++;
                    } else if (i > centroLinha && j > centroColuna) {
                        contagemSUDESTE++;
                    }
                }
            }

            return new ContagemComidaSensor(contagemLinha, contagemColuna, contagemNOROESTE, contagemNORDESTE, contagemSUDOESTE, contagemSUDESTE);
        }

}



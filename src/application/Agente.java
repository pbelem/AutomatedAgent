package application;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.Set;
import java.util.HashSet;

public class Agente {
	private Ambiente ambiente;
	private char direcao;
	private int comidasColetadas;
	private final int totalComidasNoMapa;
	private int passos;

	private Map<Ponto, Character> memoriaMapa;
	private Stack<Ponto> caminhoPercorrido;
	private Set<Ponto> pontosVisitados;

	public Agente(Ambiente ambiente, int totalComidas) {
		this.ambiente = ambiente;
		this.direcao = 'N';
		this.comidasColetadas = 0;
		this.totalComidasNoMapa = totalComidas;
		this.passos = 0;

		this.memoriaMapa = new HashMap<>();
		this.caminhoPercorrido = new Stack<>();
		this.pontosVisitados = new HashSet<>();

		Ponto posInicial = ambiente.getPosicaoAgente();
		this.caminhoPercorrido.push(posInicial);
		this.pontosVisitados.add(posInicial);
	}

	public char[][] getSensor() {
		return ambiente.getVisaoSensor(this.direcao);
	}

	public void setDirection(char dir) {
		if (dir == 'N' || dir == 'S' || dir == 'L' || dir == 'O') {
			this.direcao = dir;
		}
	}

	public boolean move() {
		Ponto posAtual = ambiente.getPosicaoAgente();
		int novaLinha = posAtual.linha;
		int novaColuna = posAtual.coluna;

		switch (direcao) {
		case 'N':
			novaLinha--;
			break;
		case 'S':
			novaLinha++;
			break;
		case 'O':
			novaColuna--;
			break;
		case 'L':
			novaColuna++;
			break;
		}

		if (ambiente.moverAgente(novaLinha, novaColuna)) {
			passos++;
			Ponto novaPos = ambiente.getPosicaoAgente();
			pontosVisitados.add(novaPos);
			caminhoPercorrido.push(novaPos);
			return true;
		}
		return false;
	}

	public void resolver() {
		System.out.println("Iniciando busca. Total de comidas a coletar: " + totalComidasNoMapa);
		System.out.println();

		while (true) {
			Ponto posAtual = ambiente.getPosicaoAgente();

			ambiente.imprimirMapa();
			System.out.println("Direção atual: " + direcao);
			System.out.println("Comidas coletadas: " + comidasColetadas + "/" + totalComidasNoMapa);
			System.out.println("Passos dados: " + passos);
			System.out.println("----------------------------");

			ContagemComidaSensor sensorEstrategico = ambiente.getContagemDeComidaEstrategica();
			System.out.println("SENSO ESTRATEGICO:");
			System.out.println("-> Comidas na Linha: " + sensorEstrategico.naLinha());
			System.out.println("-> Comidas na Coluna: " + sensorEstrategico.naColuna());
			System.out.println("-> Quadrantes: [NOROESTE: " + sensorEstrategico.quadranteNoroeste() + ", NORDESTE: "
					+ sensorEstrategico.quadranteNordeste() + ", SUDOESTE: " + sensorEstrategico.quadranteSudoeste()
					+ ", SUDESTE: " + sensorEstrategico.quadranteSudeste() + "]");
			System.out.println("----------------------------");

				if (ambiente.getTipoPosicao(posAtual.linha, posAtual.coluna) == 'S'
						&& comidasColetadas == totalComidasNoMapa) {
					System.out.println("✅ Objetivo alcançado!");
					break;
				}

				atualizarMemoriaEVerificarComida();

				boolean conseguiuMover = decidirProximoMovimento();
				if (!conseguiuMover) {
					System.out.println("⚠️  Agente não encontrou mais movimentos possíveis. Fim da busca.");
					break;
				}

				try {
					Thread.sleep(400);
				} catch (InterruptedException ignored) {
				}
			

			imprimirResultado();
		}

	}

	private void atualizarMemoriaEVerificarComida() {
		Ponto posAgente = ambiente.getPosicaoAgente();

		if (ambiente.getTipoPosicao(posAgente.linha, posAgente.coluna) == 'o') {
			ambiente.coletarComida(posAgente.linha, posAgente.coluna);
			comidasColetadas++;
			System.out.println("Comida encontrada em " + posAgente + "! Total coletado: " + comidasColetadas + "/"
					+ totalComidasNoMapa);
		}

		char[][] visao = getSensor();
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Ponto p = new Ponto(posAgente.linha + i, posAgente.coluna + j);
				if (i == 0 && j == 0) {
					memoriaMapa.put(p, ambiente.getTipoPosicao(p.linha, p.coluna));
				} else {
					memoriaMapa.put(p, visao[i + 1][j + 1]);
				}
			}
		}
	}

	private boolean decidirProximoMovimento() {
		Ponto posAtual = ambiente.getPosicaoAgente();
		char[] direcoesPreferidas = { 'N', 'L', 'S', 'O' };

		for (char d : direcoesPreferidas) {
			Ponto proximoPonto = getPontoNaDirecao(posAtual, d);
			if (memoriaMapa.getOrDefault(proximoPonto, 'X') != 'X' && !pontosVisitados.contains(proximoPonto)) {
				setDirection(d);
				if (move()) {
					return true;
				}
			}
		}

		if (!caminhoPercorrido.isEmpty()) {
			caminhoPercorrido.pop();
		}

		if (!caminhoPercorrido.isEmpty()) {
			Ponto destinoVolta = caminhoPercorrido.peek();
			char dirParaVoltar = getDirecaoParaPonto(posAtual, destinoVolta);
			setDirection(dirParaVoltar);
			if (ambiente.moverAgente(destinoVolta.linha, destinoVolta.coluna)) {
				passos++;
				return true;
			}
		}

		return false;
	}

	private Ponto getPontoNaDirecao(Ponto origem, char dir) {
		switch (dir) {
		case 'N':
			return new Ponto(origem.linha - 1, origem.coluna);
		case 'S':
			return new Ponto(origem.linha + 1, origem.coluna);
		case 'O':
			return new Ponto(origem.linha, origem.coluna - 1);
		case 'L':
			return new Ponto(origem.linha, origem.coluna + 1);
		default:
			return origem;
		}
	}

	private char getDirecaoParaPonto(Ponto origem, Ponto destino) {
		if (destino.linha < origem.linha)
			return 'N';
		if (destino.linha > origem.linha)
			return 'S';
		if (destino.coluna < origem.coluna)
			return 'O';
		if (destino.coluna > origem.coluna)
			return 'L';
		return 'N';
	}

	private void imprimirResultado() {
		System.out.println("\n--- FIM DA SIMULAÇÃO ---");
		System.out.println("Comidas coletadas: " + comidasColetadas + "/" + totalComidasNoMapa);
		System.out.println("Total de passos: " + passos);
		int pontuacao = (comidasColetadas * 10) - passos;
		System.out.println("PONTUAÇÃO FINAL: " + pontuacao);
	}
}
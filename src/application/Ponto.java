package application;

import java.util.Objects;

public class Ponto {
    public final int linha;
    public final int coluna;

    public Ponto(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ponto ponto = (Ponto) o;
        return linha == ponto.linha && coluna == ponto.coluna;
    }

    @Override
    public int hashCode() {
        return Objects.hash(linha, coluna);
    }

    @Override
    public String toString() {
        return "Ponto(" + linha + ", " + coluna + ")";
    }
}
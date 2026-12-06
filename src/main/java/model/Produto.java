package model;

import java.math.BigDecimal;

public record Produto(
        long id,
        String nome,
        long categoriaId,
        String descricao,
        BigDecimal preco,
        int estoque) {
    public Produto {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do produto é obrigatória.");
        }
        if (preco == null || preco.signum() < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo.");
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}

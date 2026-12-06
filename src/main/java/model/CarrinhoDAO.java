package model;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CarrinhoDAO {
    public void salvar(long clienteId, Map<Long, Integer> carrinho) {
        BancoDados.transacionar(estado -> {
            Map<String, Integer> itens = new LinkedHashMap<>();
            carrinho.forEach((produtoId, quantidade) ->
                    itens.put(Long.toString(produtoId), quantidade));
            if (itens.isEmpty()) {
                estado.carrinhos.remove(Long.toString(clienteId));
            } else {
                estado.carrinhos.put(Long.toString(clienteId), itens);
            }
            return null;
        });
    }

    public void excluir(long clienteId) {
        BancoDados.transacionar(estado -> {
            estado.carrinhos.remove(Long.toString(clienteId));
            return null;
        });
    }
}

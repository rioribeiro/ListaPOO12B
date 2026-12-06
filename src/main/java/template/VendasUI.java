package template;

import io.javelit.core.Jt;
import model.Venda;
import service.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class VendasUI {
    private VendasUI() {
    }

    public static void main() {
        Jt.header("Vendas e pedidos").use();
        List<Venda> vendas = Service.vendaListar();
        if (vendas.isEmpty()) {
            Jt.info("Ainda não há vendas registradas.").use();
            return;
        }
        Jt.table(linhas(vendas, true)).use();
    }

    public static List<Map<String, Object>> linhas(List<Venda> vendas, boolean incluirCliente) {
        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Venda venda : vendas) {
            Map<String, Object> linha = UIUtil.linha("Pedido", venda.id());
            if (incluirCliente) {
                linha.put("Cliente", venda.clienteNome());
            }
            linha.put("Data", venda.data());
            linha.put("Itens", venda.itens().stream()
                    .map(item -> item.produtoNome() + " x" + item.quantidade())
                    .reduce((first, second) -> first + ", " + second)
                    .orElse(""));
            linha.put("Total", UIUtil.moeda(venda.total()));
            linhas.add(linha);
        }
        return linhas;
    }
}

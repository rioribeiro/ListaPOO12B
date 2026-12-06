package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class VendaDAO extends DAOGenerico<Venda> {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected List<Venda> registros(BancoDados.Estado estado) {
        return estado.vendas;
    }

    @Override
    protected long id(Venda venda) {
        return venda.id();
    }

    @Override
    protected IllegalArgumentException registroNaoEncontrado() {
        return new IllegalArgumentException("Venda não encontrada.");
    }

    @Override
    public List<Venda> listar() {
        return super.listar().stream()
                .sorted((first, second) -> Long.compare(second.id(), first.id()))
                .toList();
    }

    public List<Venda> listarCliente(long clienteId) {
        return listar().stream()
                .filter(venda -> venda.clienteId() == clienteId)
                .toList();
    }

    public Venda finalizarCompra(long clienteId, String clienteNome, Map<Long, Integer> carrinho) {
        return BancoDados.transacionar(estado -> {
            if (carrinho == null) {
                throw new IllegalArgumentException("O carrinho está inválido.");
            }
            if (carrinho.isEmpty()) {
                throw new IllegalArgumentException("O carrinho está vazio.");
            }
            for (Map.Entry<Long, Integer> item : carrinho.entrySet()) {
                if (item.getKey() == null || item.getValue() == null || item.getValue() <= 0) {
                    throw new IllegalArgumentException("O carrinho contém um item inválido.");
                }
                Produto produto = estado.produtos.stream()
                        .filter(candidate -> candidate.id() == item.getKey())
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Um produto do carrinho não está mais disponível."));
                if (item.getValue() > produto.estoque()) {
                    throw new IllegalArgumentException(
                            "Estoque insuficiente para o produto " + produto.nome() + ".");
                }
            }

            List<VendaItem> itens = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (Map.Entry<Long, Integer> item : carrinho.entrySet()) {
                for (int i = 0; i < estado.produtos.size(); i++) {
                    Produto produto = estado.produtos.get(i);
                    if (produto.id() == item.getKey()) {
                        itens.add(new VendaItem(
                                produto.id(), produto.nome(), item.getValue(), produto.preco()));
                        total = total.add(produto.preco().multiply(BigDecimal.valueOf(item.getValue())));
                        estado.produtos.set(i, new Produto(
                                produto.id(), produto.nome(), produto.categoriaId(), produto.descricao(),
                                produto.preco(), produto.estoque() - item.getValue()));
                        break;
                    }
                }
            }
            Venda venda = new Venda(
                    estado.gerarId(), clienteId, clienteNome,
                    LocalDateTime.now().format(DATE_FORMAT), List.copyOf(itens),
                    total.setScale(2, RoundingMode.HALF_UP));
            adicionar(estado, venda);
            estado.carrinhos.remove(Long.toString(clienteId));
            return venda;
        });
    }
}

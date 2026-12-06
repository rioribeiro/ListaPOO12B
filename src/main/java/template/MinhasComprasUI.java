package template;

import io.javelit.core.Jt;
import model.Cliente;
import model.Venda;
import service.Service;

import java.util.List;

public final class MinhasComprasUI {
    private MinhasComprasUI() {
    }

    public static void main(Cliente cliente) {
        Jt.header("Minhas compras").use();
        List<Venda> vendas = Service.vendaListarCliente(cliente.id());
        if (vendas.isEmpty()) {
            Jt.info("Você ainda não realizou compras.").use();
            return;
        }
        Jt.table(VendasUI.linhas(vendas, false)).use();
    }
}

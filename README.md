# Lista POO 12B — Comércio eletrônico

Aplicação de comércio eletrônico em Java com Javelit, JBang e Maven, baseada no projeto da Lista POO 11. A arquitetura mantém as camadas `model`, `service` e `template`.

## Requisitos

- JDK 25 ou superior
- [JBang](https://www.jbang.dev/)
- Maven

## Executar

Na raiz do projeto:

```powershell
jbang src/main/java/App.java
```

Abra [http://localhost:8080](http://localhost:8080). Os dados locais são salvos em `data/comercio.json`. A conta administrativa inicial é `admin` / `1234`.

Os formulários agrupam os campos em componentes `form` do Javelit, com chaves estáveis e botão de envio associado ao próprio formulário. Isso preserva a navegação por Tab e o processamento no primeiro clique.

## Persistência e herança

`DAOGenerico<T>` centraliza listagem, busca por ID, inclusão, atualização e exclusão. `CategoriaDAO`, `ClienteDAO`, `ProdutoDAO` e `VendaDAO` herdam essas operações e fornecem o acesso à coleção e ao identificador do tipo. As subclasses mantêm apenas suas regras específicas, como impedir a remoção de clientes/produtos associados a carrinhos e vendas. `CarrinhoDAO` é especializado: o carrinho é uma coleção por cliente, não um registro com ID próprio.

```mermaid
classDiagram
    class DAOGenerico~T~ {
        +listar() List~T~
        +buscarId(id) T
        #inserir(criar) T
        +atualizar(entidade)
        +excluir(id)
        #validarExclusao(estado, entidade)
    }
    class CategoriaDAO
    class ClienteDAO
    class ProdutoDAO
    class VendaDAO
    class CarrinhoDAO {
        +salvar(clienteId, carrinho)
        +excluir(clienteId)
    }
    class BancoDados {
        +consultar(consulta)
        +transacionar(operacao)
    }
    class Estado {
        +categorias
        +clientes
        +produtos
        +vendas
        +carrinhos
    }
    DAOGenerico~T~ <|-- CategoriaDAO
    DAOGenerico~T~ <|-- ClienteDAO
    DAOGenerico~T~ <|-- ProdutoDAO
    DAOGenerico~T~ <|-- VendaDAO
    DAOGenerico~T~ ..> BancoDados : usa
    CarrinhoDAO ..> BancoDados : usa
    BancoDados *-- Estado
    Estado o-- Categoria
    Estado o-- Cliente
    Estado o-- Produto
    Estado o-- Venda
```

## Validações e exceções

- As entidades rejeitam dados obrigatórios ausentes, preços/estoques/quantidades negativos e datas de venda futuras.
- O serviço valida e-mail, categoria, estoque e quantidade no carrinho; o checkout valida novamente os itens e o estoque dentro da transação.
- A exclusão de produtos/contas com carrinho ou vendas é impedida. A interface captura `IllegalArgumentException` e apresenta a mensagem ao usuário.

## Verificação

```powershell
mvn test
jbang AppTest.java
```

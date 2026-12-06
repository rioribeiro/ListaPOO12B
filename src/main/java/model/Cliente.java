package model;

public record Cliente(
        long id,
        String nome,
        String email,
        String fone,
        String salt,
        String senhaHash,
        boolean admin) {
    public Cliente {
        exigirTexto(nome, "O nome do cliente é obrigatório.");
        exigirTexto(email, "O e-mail do cliente é obrigatório.");
        exigirTexto(salt, "O salt da senha é obrigatório.");
        exigirTexto(senhaHash, "A senha do cliente é obrigatória.");
    }

    @Override
    public String toString() {
        return nome + " — " + email;
    }

    private static void exigirTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}

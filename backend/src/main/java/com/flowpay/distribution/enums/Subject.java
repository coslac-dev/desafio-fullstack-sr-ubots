package com.flowpay.distribution.enums;

public enum Subject {
    PROBLEMAS_CARTAO("Problemas com cartão"),
    CONTRATACAO_EMPRESTIMO("Contratação de empréstimo"),
    OUTROS("Outros assuntos");

    private final String description;

    Subject(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

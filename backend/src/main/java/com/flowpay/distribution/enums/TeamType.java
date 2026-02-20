package com.flowpay.distribution.enums;

public enum TeamType {
    CARTOES("Time Cartões"),
    EMPRESTIMOS("Time Empréstimos"),
    OUTROS("Time Outros Assuntos");

    private final String displayName;

    TeamType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static TeamType fromSubject(Subject subject) {
        return switch (subject) {
            case PROBLEMAS_CARTAO -> CARTOES;
            case CONTRATACAO_EMPRESTIMO -> EMPRESTIMOS;
            case OUTROS -> OUTROS;
        };
    }
}

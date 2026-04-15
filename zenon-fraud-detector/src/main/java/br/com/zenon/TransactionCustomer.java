package br.com.zenon;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String nameOrig, BigDecimal oldBalance, BigDecimal newBalance){

    public TransactionCustomer {
        Objects.requireNonNull(nameOrig);
        Objects.requireNonNull(oldBalance);
        Objects.requireNonNull(newBalance);

        if (oldBalance.signum() < 0) throw new IllegalArgumentException("O valor de 'oldBalance' deve ser maior que 0. Valor lido: " + oldBalance);
        if (newBalance.signum() < 0) throw new IllegalArgumentException("O valor de 'newBalance' deve ser maior que 0. Valor lido: " + newBalance);
        if (nameOrig.trim().isEmpty()) throw new IllegalArgumentException("O nome não pode ser vazio");
    }

}

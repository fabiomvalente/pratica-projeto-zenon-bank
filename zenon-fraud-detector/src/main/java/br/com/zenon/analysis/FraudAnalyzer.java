package br.com.zenon.analysis;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    public long countFrauds() {
        return fraudStream()
                .count();
    }

    public List<BigDecimal> topValueFraudsAmounts(int limitFraudCount) {
        return orderValuesStream()
                .map(Transaction::amount)
                .limit(limitFraudCount)
                .toList();
    }

    private Stream<Transaction> orderValuesStream() {
        return fraudStream()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }

    public List<String> topSuspiciousClients(int limitFraudCount) {
        return orderValuesStream()
                .map( transaction -> transaction.origin().name())
                .limit(limitFraudCount)
                .toList();

    }

    private Stream<Transaction> fraudStream() {
        return transactions
                .stream()
                .filter((Transaction::isFraud));
    }

    public BigDecimal calculateTotalFraudeLoss() {
        return fraudStream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType,Long> countFraudsByType() {
        return fraudStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }
}

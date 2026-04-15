package br.com.zenon;

import java.math.BigDecimal;

public class Main {

    void main() {
        var t1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false);

        var t2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")), true, false);

        IO.println(t1);
        IO.println(t2);
        IO.println("*".repeat(80));
        var ing = new TransactionIngestor();
        var lista = ing.readOldSchool("data/paysim dataset.csv");
        IO.println(lista.size());
        lista.stream().limit(10).forEach(IO::println);
        IO.println("-".repeat(20));
        var lista2 = ing.read("data/paysim dataset.csv");
        IO.println(lista2.size());
        lista2.stream().limit(10).forEach(IO::println);
        IO.println("=".repeat(80));
        var lista3 = ing.read("data/paysim_with_bad_data.csv");
        IO.println(lista3.size());
        lista3.forEach(IO::println);
    }
}

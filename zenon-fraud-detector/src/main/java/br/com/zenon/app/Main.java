package br.com.zenon.app;

// import java.math.BigDecimal;
// import java.util.List;
// import java.util.Map;

import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.repository.TransactionListRepository;
import br.com.zenon.repository.TransactionMapRepository;
import br.com.zenon.repository.TransactionRepository;

public class Main {

    void main(String[] args) {
        /*var t1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false);

        var t2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")), true, false);
        // Imprime os objetos
        IO.println(t1);
        IO.println(t2);
        IO.println("*".repeat(80));*/
        // Lista usando métodos obsoletos (io)
        var transactions = new TransactionIngestor();
        /*var lista = transactions.readOldSchool("data/paysim dataset.csv");
        IO.println(lista.size());
        lista.stream().limit(10).forEach(IO::println);
        IO.println("-".repeat(20));
        // Lista usando métodos modernos (NIO)
        var lista2 = transactions.read("data/paysim dataset.csv",100);
        IO.println(lista2.size());
        lista2.stream().limit(10).forEach(IO::println);
        IO.println("=".repeat(80));
        // Lista com tratamento de erros
        var lista3 = transactions.read("data/paysim_with_bad_data.csv", 100);
        IO.println(lista3.size());
        lista3.forEach(IO::println);
        // Lista 50000 itens para filtros, somas etc.
        var lista4 = transactions.read("data/paysim dataset.csv", 50_000);
        var fraudAnalyser = new FraudAnalyzer(lista4);
        // Contagem de fraudes
        var fraudCount = fraudAnalyser.countFrauds();
        IO.println("-".repeat(80));
        IO.println(String.format("Total de fraudes: %s", fraudCount));
        // Top 5 fraudes de maior valor
        int limitFraudCount = 5;
        List<BigDecimal> highestFraudsAmounts = fraudAnalyser.topValueFraudsAmounts(limitFraudCount);
        IO.println(String.format("Top %d fraudes de maior valor:", limitFraudCount));
        highestFraudsAmounts.forEach(amount -> IO.println(" - %12.2f".formatted(amount)));
        // Top 5 clientes suspeitos
        IO.println("-".repeat(80));
        List<String> names = fraudAnalyser.topSuspiciousClients(limitFraudCount);
        IO.println(String.format("Top %d clientes suspeitos:", limitFraudCount));
        names.forEach(client -> IO.println(" - " + client));
        IO.println("-".repeat(80));
        // Calcule o prejuízo total causado pelas fraudes
        BigDecimal totalFraudLoss = fraudAnalyser.calculateTotalFraudeLoss();
        IO.println(String.format("Prejuízo total: %12.2f", totalFraudLoss));
        IO.println("-".repeat(80));
        Map<TransactionType, Long> fraudCountByTypes = fraudAnalyser.countFraudsByType();
        IO.println("Fraudes por tipo: ");
        fraudCountByTypes.forEach(((TransactionType type, Long count) ->
                IO.println(String.format(" - %-12s -> %-12d", type, count))));*/
        TransactionRepository listRepository;

        IO.println("*".repeat(150));
        var lista5 = transactions.read("data/paysim dataset.csv", 100_000);
        listRepository = new TransactionListRepository(lista5);
        String var1 = "C1231006815";
        listRepository.findByOriginName(var1)
                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : " + var1));
        String var2 = "C12345";
        listRepository.findByOriginName(var2)
                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : " + var2));

        long startTime = System.nanoTime();
        String var3 = "C1868032458";
        listRepository.findByOriginName(var3)
                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : " + var3));
        long endTime = System.nanoTime();
        IO.println("Tempo de pesquisa: - usando List (ms) " + (endTime - startTime) / 1_000_000.0 + "s");

        listRepository = new TransactionMapRepository(lista5);
        startTime = System.nanoTime();
        listRepository.findByOriginName(var3)
                .ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : " + var2));
        endTime = System.nanoTime();
        IO.println("Tempo de pesquisa: - usando Map (ms) " + (endTime - startTime) / 1_000_000.0 + "s");

        if (args.length > 0) {
            IO.println("Argumentos: " + String.join(" ", args));
        }
    }
}

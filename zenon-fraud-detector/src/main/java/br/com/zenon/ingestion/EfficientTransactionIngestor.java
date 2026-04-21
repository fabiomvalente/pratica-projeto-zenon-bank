package br.com.zenon.ingestion;

import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.TransactionType;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int LINE_BATCH_SIZE = 2_500;

    private final Semaphore dbPermits = new Semaphore(100);

    public void readAsBatch(String filename, Consumer<List<Transaction>> batchConsumer) {
        Path path = Path.of(filename);
        // try (ExecutorService executor = Executors.newFixedThreadPool(10);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(path).skip(1) ){  //.limit(FRAUD_LIMIT)
            var iterator = lines.iterator();
            List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);
            while (iterator.hasNext()) {
                String line = iterator.next();
                lineBatch.add(line);
                if (lineBatch.size() >= LINE_BATCH_SIZE) {
                    IO.println("Ececutando batch Ingestor com " + lineBatch.size() + " linhas");
                    final List<String> lineBatchCopy = List.copyOf(lineBatch);
                    executor.submit(() -> executeBatch(lineBatchCopy, batchConsumer));
                    lineBatch.clear();
                }
            }
            if (!lineBatch.isEmpty()) {
                IO.println("Ececutando batch final com " + lineBatch.size() + " linhas");
                final List<String> lineBatchCopy = List.copyOf(lineBatch);
                executor.submit(() -> executeBatch(lineBatchCopy, batchConsumer));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionBatch = lineBatch
                .stream()
                .map(this::parseOptionalTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        try {
            // Usando Sermáforo para validar equivalência com Threads reais - Neste cenário, não compensa
            dbPermits.acquire();
            try {
                batchConsumer.accept(transactionBatch);
            } finally {
                dbPermits.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void readAsStream(String fileName, Consumer<Transaction> consumer) {
        Path path = Path.of(fileName);
        try (Stream<String> lines = Files.lines(path)){
            lines
                .skip(1)
                // .limit(FRAUD_LIMIT)
                .map(this::parseOptionalTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<Transaction> parseOptionalTransaction(String line) {
        try {
            String[] chunks = line.split(",");
            int step = Integer.parseInt(chunks[0]);
            TransactionType type = TransactionType.valueOf(chunks[1]);
            BigDecimal amount = new BigDecimal(chunks[2]);
            TransactionCustomer origin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            TransactionCustomer recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));
            boolean isFraud = chunks[9].equals("1");
            boolean isFlaggedFraud = chunks[10].equals("1");
            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));
        } catch (Exception e) {
            System.err.println("Erro ao ler linha: " + line + " | " + e);
        }
        return Optional.empty();
    }

}

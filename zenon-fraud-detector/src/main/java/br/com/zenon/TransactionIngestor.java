package br.com.zenon;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TransactionIngestor {

    List<Transaction> transactions = new ArrayList<>();

    @Deprecated
    public List<Transaction> readOldSchool(String fileName) {
        try (FileInputStream fis = new FileInputStream(fileName);
            Scanner sc = new Scanner(fis)) {
            int lineCount = 0;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                lineCount++;
                if (lineCount == 1) {continue;}
                if (lineCount > 1001) {break;}

                Transaction transaction = parseTransaction(line);
                transactions.add(transaction);
            }
            return transactions;
        } catch (Exception e) {
            throw new RuntimeException("Arquivo não encontrado " + fileName, e);
        }
    }

    private Transaction parseTransaction(String line) {
        try {
            String[] chunks = line.split(",");
            int step = Integer.parseInt(chunks[0]);
            TransactionType type = TransactionType.valueOf(chunks[1]);
            BigDecimal amount = new BigDecimal(chunks[2]);
            TransactionCustomer origin = new TransactionCustomer(chunks[3], new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            TransactionCustomer recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]), new BigDecimal(chunks[8]));
            boolean isFraud = chunks[9].equals("1");
            boolean isFlaggedFraud = chunks[10].equals("1");
            return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
        } catch (Exception e) {
            System.err.println("Erro ao ler linha: " + line + " | " + e);
        }
        return null;
    }

    public List<Transaction> read(String fileName, int numeroLinhas) {
        Path path = Path.of(fileName);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1)
                    .limit(numeroLinhas)
                    .map(this::parseOptionalTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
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

    private void CarregarDados(int numeroLinhas) {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < numeroLinhas; i++) {
            transactions.add(new Transaction(i, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                    new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                    new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false));
        }
    }
}

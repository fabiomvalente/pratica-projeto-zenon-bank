package br.com.zenon.report;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

	public TransactionReport() {}

	private record ReportTransaction(BigDecimal amount, boolean isFraud) {
	}

	public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {

		private static final Statistics ZERO = new Statistics(0,0,BigDecimal.ZERO);

		private Statistics addReportTransaction(ReportTransaction rt){
			return new Statistics(
					totalTransactions + 1,
					totalFrauds + (rt.isFraud ? 1 : 0),
					totalAmount.add(rt.amount));
		}

		public Statistics add(Statistics other) {
			return new Statistics(
					totalTransactions + other.totalTransactions,
					totalFrauds + other.totalFrauds,
					totalAmount.add(other.totalAmount));
		}
	}

	public Statistics generateReport(String filename) {
		Path path = Path.of(filename);
		try (Stream<String> lines = Files.lines(path)){
			return lines
				.skip(1)
				.map(this::parseReportTransaction)
				.filter(Optional::isPresent)
				.map(Optional::get)
				.reduce(
						Statistics.ZERO,
						Statistics::addReportTransaction,
						Statistics::add);

				//.forEach(System.out::println);
		} catch (Exception e) {
			throw new RuntimeException("Erro ao Ler o arquivo [%s]".formatted(filename), e);
		}
	}

	private Optional<ReportTransaction> parseReportTransaction(String line) {
		try {
			String[] chunks = line.split(",");
			if (chunks[2] == null || chunks[2].trim().isEmpty()) throw new IllegalArgumentException("O valor de amount não pode ser vazio");
			BigDecimal amount = new BigDecimal(chunks[2]);
			boolean isFraud = chunks[9].equals("1");
			return Optional.of(new ReportTransaction(amount, isFraud) );
		} catch (Exception e) {
			System.err.println("Erro ao ler linha: " + line + " | " + e);
		}
		return Optional.empty();
	}

}

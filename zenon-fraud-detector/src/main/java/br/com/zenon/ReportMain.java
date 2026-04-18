package br.com.zenon;

import br.com.zenon.TransactionReport.Statistics;

public class ReportMain {
	void main() {
		TransactionReport transactionRepor = new TransactionReport();
		Statistics statistics = transactionRepor.generateReport("data/paysim dataset.csv");
		IO.println("""
			Total de Linhas: %d
			Total de Fraudes: %d
			Valor Total: %.2f
			""".formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));
	}

}

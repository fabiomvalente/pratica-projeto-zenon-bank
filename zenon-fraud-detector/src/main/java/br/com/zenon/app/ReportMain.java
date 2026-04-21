package br.com.zenon.app;

import br.com.zenon.report.TransactionReport;
import br.com.zenon.report.TransactionReport.Statistics;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import static java.util.Currency.getInstance;

public class ReportMain {
	void main(String[] args) {
		String language = args.length > 0 ? args[0] : "pt";
		var locale = Locale.of(language);  //País não utilizado porque adicionamos o tipo abaixo "USD"
		var integerFormatter = NumberFormat.getIntegerInstance(locale);
		var currencyFormatter = NumberFormat.getCurrencyInstance(locale);
		currencyFormatter.setCurrency(getInstance("USD"));

		ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);

		TransactionReport transactionRepor = new TransactionReport();
		Statistics statistics = transactionRepor.generateReport("data/paysim dataset.csv");

		String fmtTotalTransactions = integerFormatter.format(statistics.totalTransactions());
		String fmtTotalFrauds = integerFormatter.format(statistics.totalFrauds());
		String fmtTotalAmount = currencyFormatter.format(statistics.totalAmount());

		String msgTotalTransactions = resourceBundle.getString("label.total.transactions");
		String msgTotalFrauds = resourceBundle.getString("label.total.frauds");
		String msgTotalAmount = resourceBundle.getString("label.total.amount");

		IO.println("""
			%s: %s
			%s: %s
			%s: %s
			""".formatted(
				msgTotalTransactions, fmtTotalTransactions,
				msgTotalFrauds, fmtTotalFrauds,
				msgTotalAmount, fmtTotalAmount));
	}

}

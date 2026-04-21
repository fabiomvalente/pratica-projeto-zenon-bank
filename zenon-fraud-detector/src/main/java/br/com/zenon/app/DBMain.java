package br.com.zenon.app;

import br.com.zenon.ingestion.TransactionIngestor;
import br.com.zenon.config.ConnectionFactory;
import br.com.zenon.model.Transaction;
import br.com.zenon.repository.TransactionSQLRepository;
import br.com.zenon.util.Utils;

import java.util.List;

public class DBMain{

	void main() {
		ConnectionFactory.getConnection();
		IO.println("Conexão com Banco de dados estabelecida com sucesso!");

		var repository = new TransactionSQLRepository();
		/* Testes de validação
		var t1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
				new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
				new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false);
		repository.save(t1);*/

		long startTimeSQL = System.nanoTime();
		var transactionIngestor = new TransactionIngestor();
		List<Transaction> transactions = transactionIngestor.read("data/paysim dataset.csv", 10_000);
		IO.println(transactions.size());
		transactions.forEach(repository::save);
		long endTime = System.nanoTime();
		IO.println("Tempo de inserção dos 10.000 registros: - BD " + Utils.converte_imprime_tempo_em_segundos(startTimeSQL, endTime));

		// String var3 = "C1868032458";
		// repository.findByOriginName(var3)
		// 		.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : " + var3));

		repository.findByOriginName("C1231006815")
				.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : C1231006815"));
		repository.findByOriginName("C12345")
				.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada : C12345"));
/*(
		10000
		Iniciando adição dos registros no banco de dados
		Tempo de ingestão dos 10.000 registros: - BD (ms) 30935.6398s

		Process finished with exit code 0
*/
	}
}

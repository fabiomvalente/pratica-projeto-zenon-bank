package br.com.zenon.ingestion;

import br.com.zenon.repository.TransactionSQLRepository;
import br.com.zenon.util.Utils;

public class DBIngestionMain {

	void main() {
		var repository = new TransactionSQLRepository();

		// var transactionIngestor = new TransactionIngestor();
		var transactionIngestor = new EfficientTransactionIngestor();

		long startTimeSQL = System.nanoTime();
		IO.println("Lendo arquivo CSV");
		// List<Transaction> transactions =
		// transactionIngestor.readAsStream("data/paysim dataset.csv",
		// 		repository::save);
		transactionIngestor.readAsBatch("data/paysim dataset.csv", repository::saveAll);

		// IO.println(transactions.size() + " registros lidos em %s".formatted(Utils.converte_imprime_tempo_em_segundos(startTimeSQL, System.nanoTime())));

		// IO.println("Iniciando adição dos registros no banco de dados");
		// repository.saveAll(transactions);

		long endTime = System.nanoTime();
		IO.println("Tempo de ingestão de todos registros no BD em %s".formatted(Utils.converte_imprime_tempo_em_segundos(startTimeSQL, endTime)));

/*      Sem mudar autocommit
		Lendo arquivo CSV
		10000 registros lidos em 0,86 segundos
		Iniciando adição dos registros no banco de dados
		Tempo de ingestão dos 10.000 registros: - BD (ms) 31015.6602s

		Com autocommit
		Tempo de ingestão dos 10.000 registros: - BD (ms) 7907.5753s

		Com argumento: ?rewriteBatchedStatements=true
		Tempo de ingestão dos 10.000 registros: - BD em 1.467s

		Troca do metodo de leitura para usar Stream direto
		Tempo de ingestão dos 10.000 registros: - BD em 0.819s
		*Com limitação rodou melhor (?)
		Tempo de ingestão dos 10.000 registros: - BD em 0.785s

		Stream (salvando um a um - novamente)
		Tempo de ingestão dos 10.000 registros: - BD em 94.988s

		Lendo arquivo CSV
		Tempo de ingestão dos 10.000 registros: - BD em 0.726s

		Com 10 threads e 2 grupos de 5000 registros e gravando 10000 registros por vez
		Tempo de ingestão dos 10.000 registros: - BD em 0.591s

		Com 10 threads e 2 grupos de 5000 registros e gravando 10000 registros por vez
		Tempo de ingestão de 6.362.620 registros: - BD em 23.439s
*/
	}
}

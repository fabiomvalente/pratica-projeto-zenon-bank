package br.com.zenon.repository;

import br.com.zenon.config.ConnectionFactory;
import br.com.zenon.model.Transaction;
import br.com.zenon.model.TransactionCustomer;
import br.com.zenon.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository{
	private static final int JDBC_BATCH_SIZE = 1000;

	@Override
	public void save(Transaction transaction) {
		String sql = """
			insert into transactions
			(step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
			values (?,?,?,?,?,?,?,?,?,?,?);
			""";
		try (Connection conn = ConnectionFactory.getConnection();
		     PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, transaction.step());
			ps.setString(2, transaction.type().name());
			ps.setBigDecimal(3, transaction.amount());
			ps.setString(4, transaction.origin().name());
			ps.setBigDecimal(5, transaction.origin().oldBalance());
			ps.setBigDecimal(6, transaction.origin().newBalance());
			ps.setString(7, transaction.recipient().name());
			ps.setBigDecimal(8, transaction.recipient().oldBalance());
			ps.setBigDecimal(9, transaction.recipient().newBalance());
			ps.setBoolean(10, transaction.isFraud());
			ps.setBoolean(11, transaction.isFlaggedFraud());

			ps.execute();
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao salvar nova transação",e);
		}
	}

	@Override
	public Optional<Transaction> findByOriginName(String originName) {
		String sql = """
			SELECT id, step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient,
				old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud
			FROM transactions
			WHERE name_origin = ?
			ORDER BY step
			LIMIT 1
			""";
		try (Connection conn = ConnectionFactory.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, originName);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					IO.println(rs.getString("name_origin"));
					Transaction transaction = mapReusultSetToTransaction(rs);
					return Optional.of(transaction);
				} else IO.println("Nenhum resultado encontrado para nome: " + originName);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao buscar transação da origem: " + originName, e);
		}
		return Optional.empty();
	}

	private Transaction mapReusultSetToTransaction(ResultSet rs) {
		try {
			int step = rs.getInt("step");
			TransactionType type = TransactionType.valueOf(rs.getString("type"));
			BigDecimal amount = rs.getBigDecimal("amount");
			TransactionCustomer origin = new TransactionCustomer(rs.getString("name_origin"), rs.getBigDecimal("old_balance_origin"), rs.getBigDecimal("new_balance_origin"));
			TransactionCustomer recipient = new TransactionCustomer(rs.getString("name_recipient"), rs.getBigDecimal("old_balance_recipient"), rs.getBigDecimal("new_balance_recipient"));
			boolean isFraud = rs.getBoolean("is_fraud");
			boolean ifFlaggedFraud = rs.getBoolean("is_flagged_fraud");
			return new Transaction(step, type, amount, origin, recipient, isFraud, ifFlaggedFraud);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public void saveAll(List<Transaction> transactions) {
		String sql = """
			insert into transactions
			(step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
			values (?,?,?,?,?,?,?,?,?,?,?);
			""";
		try (Connection conn = ConnectionFactory.getConnection()) {
			conn.setAutoCommit(false);
			int contaRegLote = 0;
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				for (Transaction transaction: transactions) {
					ps.setInt(1, transaction.step());
					ps.setString(2, transaction.type().name());
					ps.setBigDecimal(3, transaction.amount());
					ps.setString(4, transaction.origin().name());
					ps.setBigDecimal(5, transaction.origin().oldBalance());
					ps.setBigDecimal(6, transaction.origin().newBalance());
					ps.setString(7, transaction.recipient().name());
					ps.setBigDecimal(8, transaction.recipient().oldBalance());
					ps.setBigDecimal(9, transaction.recipient().newBalance());
					ps.setBoolean(10, transaction.isFraud());
					ps.setBoolean(11, transaction.isFlaggedFraud());
					// IO.println("Salvando transação: " + transaction.origin().name() + " - " + transaction.amount());
					ps.addBatch();

					if (++contaRegLote == JDBC_BATCH_SIZE) {
						IO.println("Executando lote de %d registros".formatted(JDBC_BATCH_SIZE));
						ps.executeBatch();
						conn.commit();
						contaRegLote = 0;
					}
				}
				IO.println("Executando lote remanescente");
				ps.executeBatch();
				conn.commit();
			} catch (SQLException e) {
				try{
					conn.rollback();
				} catch (SQLException ex) {
					throw new RuntimeException("Erro ao executar rollback", ex);
				}
				throw new RuntimeException("Erro ao salvar nova transação", e);
			} finally {
				conn.setAutoCommit(true);
			}

		}
		catch (SQLException e) {
			throw new RuntimeException("Erro ao conectar com o BD MySQL", e);
		}

	}
}

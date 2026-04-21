package br.com.zenon.util;

public class Utils {

	private Utils() {}

	public static String converte_imprime_tempo_em_segundos(long startTime, long finalTime) {
		long elapsedNanos = finalTime - startTime;
		long elapsedMillis = elapsedNanos / 1_000_000;
		long seconds = elapsedMillis / 1000;
		long millis = elapsedMillis % 1000;
		return seconds + "." + String.format("%03d", millis) + "s";
	}

}
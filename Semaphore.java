import java.util.concurrent.TimeUnit;

public class Semaphore {
	private int permits;

	public Semaphore(int initialPermits) {
		this.permits = initialPermits;
	}

	public synchronized void acquire() throws InterruptedException {
		while (permits == 0) {
			wait();
		}
		permits--;
	}

	public synchronized boolean tryAcquire(long timeoutMillis)
			throws InterruptedException {
		if (timeoutMillis < 0) {
			throw new IllegalArgumentException("timeoutMillis must not be negative");
		}

		if (permits > 0) {
			permits--;
			return true;
		}
		if (timeoutMillis == 0) {
			return false;
		}

		final long timeoutNanos = TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
		final long startedAt = System.nanoTime();
		long remainingNanos = timeoutNanos;

		while (permits == 0 && remainingNanos > 0) {
			long waitMillis = TimeUnit.NANOSECONDS.toMillis(remainingNanos);
			int waitNanos = (int) (remainingNanos
					- TimeUnit.MILLISECONDS.toNanos(waitMillis));
			wait(waitMillis, waitNanos);
			remainingNanos = timeoutNanos - (System.nanoTime() - startedAt);
		}

		if (permits == 0) {
			return false;
		}
		permits--;
		return true;
	}

	public synchronized void release() {
		if (permits == Integer.MAX_VALUE) {
			throw new IllegalStateException("semaphore permit count overflow");
		}
		permits++;
		notifyAll();
	}
}

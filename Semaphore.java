import java.util.concurrent.TimeUnit;

/**
 * A counting semaphore for coordinating access to a limited number of
 * identical resources.
 *
 * The permit count is protected by this object's monitor. A permit is
 * consumed by acquire/tryAcquire and returned by release.
 */
public class Semaphore {
	private int permits;

	public Semaphore(int initialPermits) {
		if (initialPermits < 0) {
			throw new IllegalArgumentException("initialPermits must not be negative");
		}
		this.permits = initialPermits;
	}

	/** Wait until a permit is available, then consume one. */
	public synchronized void acquire() throws InterruptedException {
		while (permits == 0) {
			wait();
		}
		permits--;
	}

	/**
	 * Wait up to {@code timeoutMillis} milliseconds for a permit.
	 * Returns false when the timeout expires without a permit becoming
	 * available.
	 */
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

	/** Return one permit and wake threads waiting to acquire one. */
	public synchronized void release() {
		if (permits == Integer.MAX_VALUE) {
			throw new IllegalStateException("semaphore permit count overflow");
		}
		permits++;
		notifyAll();
	}

	/** Alias for release, matching the signal terminology in Hospital.java. */
	public void signal() {
		release();
	}
}

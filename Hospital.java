import java.util.concurrent.ThreadLocalRandom;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.ArrayList;


public class Hospital {
	static class PatientQueue {
		private Queue<Patient> list = new ArrayDeque<>();
		private Semaphore availble = new Semaphore(1);
		private Semaphore full = new Semaphore(0);
		private Semaphore empty;
		private int size;
		private int counter;

		public PatientQueue(int size) {
			this.size = size;
			empty = new Semaphore(size);
		}

		public boolean isFull() {
			return counter == size;
		}

		public boolean tryAdd(Patient p, int timeoutMillis) {
			boolean emptyAcquired = false;
			boolean lockAcquired = false;
			boolean added = false;

			try {

				// Try to acquire an empty seat
				if (!empty.tryAcquire(timeoutMillis)) {
					return false;
				}

				emptyAcquired = true;

				// Lock the queue
				availble.acquire();
				lockAcquired = true;

				// Add patient
				list.add(p);
				counter++;

				added = true;

			} catch (InterruptedException e) {

				Thread.currentThread().interrupt();

			} finally {

				// Release queue lock
				if (lockAcquired) {
					availble.release();
				}

				if (added) {

					// Notify consumers
					full.release();

				} else if (emptyAcquired) {

					// Return the reserved empty seat
					empty.release();
				}
			}

			return added;
		}

		public void add(Patient p) {
			tryAdd(p, 0x7FFFFFFF);
		}

		public Patient poll(int timeoutMillis) {
			Patient p = null;
			try {
				if(!full.tryAcquire(timeoutMillis))
					return null;

				availble.acquire();

				p = list.poll();

				empty.release();
				availble.release();
			} catch(InterruptedException e) { return null; }
			finally {
				if(p != null)
					counter--;

				return p;
			}
		}
	}

	static final int TREATMENT_ROOMS = 2;

	static Semaphore treatmentRooms;

	static int patients_count;
	static int doctors_count;
	static int waiting_room_count;

	static ArrayList<Thread> doctors = new ArrayList<>();

	static PatientQueue outside;
	static PatientQueue waiting;

	private Thread arrivals_thread;
	private Thread receptionist_thread;

	static int treated = 0;

	static synchronized boolean done() { return treated == patients_count; }
	static synchronized void finishPatient(Patient p) { treated++; System.out.println("Patient " + p.getId() + " left."); }

	public Hospital(
			int waiting_room_size,
			int patients_size,
			int doctors_size) {

		waiting_room_count = waiting_room_size;
		patients_count = patients_size;
		doctors_count = doctors_size;

		for(int i = 0; i < doctors_count; i++) {
			int doctorId = i;
			Thread doctor = new Thread(new Doctor(doctorId, this));

			doctors.add(doctor);
		}

		outside = new PatientQueue(patients_count);
		waiting = new PatientQueue(waiting_room_count);
		treatmentRooms = new Semaphore(TREATMENT_ROOMS);

		arrivals_thread = new Thread(() -> arrivals());
		receptionist_thread = new Thread(() -> receptionist());
	}

	public void returnPatient(Patient patient) {
		// try to put back in the waiting room.
		// or send back outside

		boolean added = waiting.tryAdd(patient, 0);
		if(!added) {
			System.out.println("The waiting room is full.");
			System.out.println("Patient " + patient.getId() + " is waiting outside for an availble seat.");
			outside.add(patient);
		}
	}

	static void arrivals() {
		for(int i = 0; i < patients_count; i++) {
			Patient patient = new Patient(i);

			outside.add(patient);
			System.out.println("Patient " + patient.getId() + " arrived.");

			if(waiting.isFull()) {
				System.out.println("The waiting room is full.");
				System.out.println("Patient " + patient.getId() + " is waiting outside for an availble seat.");
			}

			try {
				Thread.sleep(200 + ThreadLocalRandom.current().nextInt(0, 100));
			} catch (InterruptedException e) { Thread.currentThread().interrupt(); }
		}
	}

	static void receptionist() {
		while(!done()) {
			Patient p = outside.poll(50);
			if(p == null) continue;

			waiting.add(p);
			System.out.println("Patient " + p.getId() + " entered the waiting room.");
		}

		// wait all doctors
		for(Thread doctor : doctors) {
			try { doctor.join(); } catch(InterruptedException e) {};
		}
	}

	public void work() {
		arrivals_thread.start();
		receptionist_thread.start();

		for(Thread doctor : doctors)
			doctor.start();
	
		try {
			arrivals_thread.join();
			receptionist_thread.join();
		} catch (InterruptedException e) { Thread.currentThread().interrupt(); }
	}
};

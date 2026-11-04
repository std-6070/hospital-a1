import java.util.Queue
import java.util.ArrayDeque
import java.util.ArrayList


public class Hospital {

	private class PatientQueue {
		private Queue<Patient> list = new ArrayDeque<>();
		private Semaphore availble = new Semaphore(1);
		private Semaphore full = new Semaphore(0);
		private Semaphore empty;

		public PatientQueue(int size) {
			empty = new Semaphore(size);
		}

		public void add(Patient p) {
			empty.wait();
			availble.wait();

			list.add(p);

			full.signal();
			availble.signal();
		}

		public Patient poll() {
			full.wait();
			availble.wait();

			Patient p = list.poll();

			empty.signal();
			availble.signal();

			return p;
		}
	}

	static final int TREATMENT_ROOMS = 2;

	static int patients_count;
	static int doctors_count;
	static int waiting_room_count;

	static ArrayList<Doctor> doctors = ArrayList<>();

	static PatientQueue outside;
	static PatientQueue waiting;

	private Thread arrivals_thread;
	private Thread receptionist_thread;

	static int treated = 0;

	static boolean done() { return treated == patients_count; }

	public Hospital(
			int waiting_room_size,
			int patients_size,
			int doctors_size) {

		waiting_room_count = waiting_room_size;
		patients_count = patients_size;
		doctors_count = doctors_size;

		for(int i = 0; i < doctors_count; i++) {
			int doctorId = i;
			Doctor d = new Doctor(doctorId);

			doctors.add(d);
		}

		outside = new PatientQueue(patients_count);
		waiting = new PatientQueue(waiting_room_count);

		arrivals_thread = new Thread(() -> arrivals());
		receptionist_thread = new Thread(() -> receptionist());
	}

	static void arrivals() {
		for(int i = 0; i < patients_count; i++) {
			int patientId = i;
			outside.add(new Patient(patientId));
		}
	}

	static void receptionist() {
		while(!done()) {
			Patient p = outside.poll();
			if(p == null) continue;

			waiting.add(p);
		}
	}

	public void work() {
		arrivals_thread.start();
		receptionist_thread.start();

		for(Doctor d : doctors) {
			d.start();
		}
	
		try {
			arrivals_thread.join();
			receptionist_thread.join();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
};

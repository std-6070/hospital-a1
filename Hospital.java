import java.util.ArrayList;

/*
 * Hospital
 *
 * Patients and Doctors are stores in here. Hospital class
 * depends on Patient->state for its operation.
 *
 * A patient is assigned as 'out side' if its state is WAITING_OUTSIDE.
 *
 * Emergency rooms are treated as a semaphore with only the hospital
 * handling it privately.
 */

public class Hospital {
	/*
	 * hospital only have 2 emergency rooms
	 */
	private const int emergency_room_count = 2;

	private ArrayList<Patient> patients;
	private ArrayList<Doctor> doctors;

	/*
	 * array of indices in patients.
	 * representing the waiting room
	 */
	private ArrayList<Patient> waitingRoom;
	private Semaphore waitingRoomSem;

	private int waitingRoomCount;

	private Semaphore waitingEmpty;
	private Smepahore waitingFull;

	/*
	 * the value stored in this semaphore represents the number
	 * of rooms in the facility.
	 */
	private Semaphore emRooms;

	public Hospital(
			int waiting_room_count,
			int patients_count,
			int doctors_count) {

		patients = new ArrayList<>(patients_count);
		doctors = new ArrayList<>(doctors_count);
		waitingRoom = new ArrayList<>(waiting_room_count);

		for(int i = 0; i < patients_count; i++) {
			Patient p = new Patient("P" + i);
			p.setState(WAITING_OUTSIDE);
			patients.add(p);
		}

		for(int i = 0; i < waiting_room_count; i++)
			waitingRoom.add(-1);

		for(int i = 0; i < doctors_count; i++) {
			Doctor d = new Doctor("D" + i);
			doctors.add(d);
		}

		emRooms = new Semaphore(emergency_room_count);
		waitingEmpty = new Semaphore(waiting_room_count);
		waitingFull = new Semaphore(0);
		waitingRoomSem = new Semaphore(1);

		waitingRoomCount = waiting_room_count;
	}

	public void work() {

		// boolean shouldExit = false;
		int pi = 0;
		int in = 0;

		for(int i = 0; i < doctors_count; i++)
			doctors.get(i).start();

		while(true) {
			
			waitingEmpty.wait();
			waitingRoomSem.wait();
			
			in = (in + 1) % waitingRoomCount;
			waitingRoom.set(in, it.next());

			waitingFull.signal();
			waitingRoomSem.signal();
		}
	}
	
	/*
	 * Doctor with index of docId in doctors is trying to acquire
	 * an emergency room.
	 */
	public int acquireRoom(Doctor doc) {
	}

	public void releaseRoom(Doctor doc, int room) {
	}

	public Patient nextPatient(Doctor doc) {
	}
	
	/*
	 * assigned doctor could operate on patient, and sends him back to the
	 * hospital.
	 */
	public void putPatient(Doctor doc, Patient patient) {
	}
};

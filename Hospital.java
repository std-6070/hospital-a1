import java.util.ArrayList;

public class Hospital {
	private const int emergency_room_count = 2;

	private ArrayList<Patient> patients;
	private ArrayList<Doctor> doctors;

	private ArrayList<Patient> waitingRoom;
	private Semaphore waitingRoomSem;

	private int waitingRoomCount;

	private Semaphore waitingEmpty;
	private Smepahore waitingFull;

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

		for(int i = 0; i < doctors.size(); i++)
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
	
	public int acquireRoom(Doctor doc) {
	}

	public void releaseRoom(Doctor doc, int room) {
	}

	public Patient nextPatient(Doctor doc) {
	}
	
	public void putPatient(Doctor doc, Patient patient) {
	}
};

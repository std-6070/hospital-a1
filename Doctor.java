import java.util.concurrent.ThreadLocalRandom;

public class Doctor implements Runnable {
    private static final int ROOM_WAIT_TIMEOUT_MILLIS = 3000;

    private int id;
    private final Hospital hospital;
    private final int minTreatmentMillis;
    private final int maxTreatmentMillis;

    public Doctor(int doctorId, Hospital hospital) {
        this(doctorId, hospital, 1000, 5000);
    }

    public Doctor(int doctorId, Hospital hospital, int minTreatmentMillis, int maxTreatmentMillis) {
        this.id = doctorId;
        this.hospital = hospital;
        this.minTreatmentMillis = minTreatmentMillis;
        this.maxTreatmentMillis = maxTreatmentMillis;
    }

    public int getId() {
        return id;
    }

    @Override
    public void run() {
        while (!hospital.done()) {
			Patient patient = hospital.waiting.poll(50);
			if(patient == null) continue;

            System.out.println("Doctor " + id + " is assigned to patient " + patient.getId() + ".");
            System.out.println("Doctor " + id + " is trying to acquire a treatment room.");

			boolean acquired = false;
			try {
				acquired = hospital.treatmentRooms.tryAcquire(ROOM_WAIT_TIMEOUT_MILLIS);
			} catch(InterruptedException e) {}

			if(!acquired) {
				// send back the waiting room
				System.out.println("Doctor " + id + " couldn\'t acquire a treatment room.");
				System.out.println("Doctor " + id + " is sending Patient " + patient.getId() + " back to the waiting room.");

				hospital.returnPatient(patient);
				continue;
			}

			System.out.println("Doctor " + id + " acquired a treatment room.");
			System.out.println("Doctor " + id + " begins treating patient " + patient.getId());

            try {
                Thread.sleep(randomTreatmentDuration());
                System.out.println("Doctor " + id + " finished treating patient " + patient.getId() + ".");
                hospital.finishPatient(patient);
            } catch (InterruptedException e) {}

			hospital.treatmentRooms.release();
			System.out.println("Doctor " + id + " released the treatment room.");

            System.out.println("Doctor " + id + " is now available.");
        }
    }

    private long randomTreatmentDuration() {
        if (minTreatmentMillis == maxTreatmentMillis) {
            return minTreatmentMillis;
        }
        return ThreadLocalRandom.current().nextInt(
                minTreatmentMillis, maxTreatmentMillis + 1);
    }
}


import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter waiting room capacity: ");
        int waiting_room_count = input.nextInt();

        System.out.print("Enter number of patients: ");
        int patients_count = input.nextInt();

        System.out.print("Enter number of doctors: ");
        int doctors_count = input.nextInt();

        Hospital hospital = new Hospital(
            waiting_room_count,
            patients_count,
            doctors_count
        );

        hospital.work();

        input.close();
    }
}

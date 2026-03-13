import java.util.*;

public class ParkingLot {

    enum Status { EMPTY, OCCUPIED, DELETED }

    private static class Spot {
        String licensePlate;
        long entryTime;
        Status status = Status.EMPTY;

        Spot() {}
    }

    private final Spot[] spots;
    private final int capacity;
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int totalParkings = 0;

    public ParkingLot(int size) {
        this.capacity = size;
        this.spots = new Spot[size];
        for (int i = 0; i < size; i++) {
            spots[i] = new Spot();
        }
    }


    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }


    public String parkVehicle(String licensePlate) {
        if (occupiedCount >= capacity) return "Parking Lot Full!";

        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;


        while (spots[currentSpot].status == Status.OCCUPIED) {
            currentSpot = (currentSpot + 1) % capacity;
            probes++;
        }


        spots[currentSpot].licensePlate = licensePlate;
        spots[currentSpot].entryTime = System.currentTimeMillis();
        spots[currentSpot].status = Status.OCCUPIED;

        occupiedCount++;
        totalProbes += probes;
        totalParkings++;

        return String.format("Assigned spot #%d (%d probes)", currentSpot, probes);
    }


    public String exitVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int checked = 0;


        while (checked < capacity && spots[currentSpot].status != Status.EMPTY) {
            if (spots[currentSpot].status == Status.OCCUPIED &&
                    spots[currentSpot].licensePlate.equals(licensePlate)) {

                long durationSec = (System.currentTimeMillis() - spots[currentSpot].entryTime) / 1000;
                double fee = Math.max(5.0, durationSec * 0.05); // Min $5, $0.05/sec for demo

                spots[currentSpot].status = Status.DELETED; // Mark as DELETED (tombstone)
                spots[currentSpot].licensePlate = null;
                occupiedCount--;

                return String.format("Spot #%d freed. Fee: $%.2f", currentSpot, fee);
            }
            currentSpot = (currentSpot + 1) % capacity;
            checked++;
        }

        return "Vehicle not found.";
    }

    public void getStatistics() {
        double occupancy = ((double) occupiedCount / capacity) * 100;
        double avgProbes = totalParkings == 0 ? 0 : (double) totalProbes / totalParkings;

        System.out.println("\n--- Parking Statistics ---");
        System.out.printf("Occupancy: %.1f%%%n", occupancy);
        System.out.printf("Avg Probes per Parking: %.2f%n", avgProbes);
    }

    public static void main(String[] args) {
        ParkingLot mallParking = new ParkingLot(500);


        System.out.println(mallParking.parkVehicle("ABC-1234"));
        System.out.println(mallParking.parkVehicle("ABC-1235"));
        System.out.println(mallParking.parkVehicle("XYZ-9999"));

        System.out.println(mallParking.exitVehicle("ABC-1234"));
        mallParking.getStatistics();
    }
}
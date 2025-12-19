// ============================================
// SMART PARKING SYSTEM - SIMPLIFIED VERSION
// ============================================
// Save as: ParkingSystem.java
// Compile: javac ParkingSystem.java
// Run: java ParkingSystem
// ============================================

import java.util.*;

// ============================================
// ENUMS
// ============================================
enum VehicleType { CAR, BIKE, TRUCK }

// ============================================
// ABSTRACT VEHICLE CLASS
// ============================================
abstract class Vehicle {
    private String regNo;
    private String color;
    private VehicleType type;
    
    public Vehicle(String regNo, String color, VehicleType type) {
        this.regNo = regNo;
        this.color = color;
        this.type = type;
    }
    
    public abstract double calculateFee(int hours);
    
    // Getters
    public String getRegNo() { return regNo; }
    public String getColor() { return color; }
    public VehicleType getType() { return type; }
    
    public void display() {
        System.out.println(regNo + " - " + type + " (" + color + ")");
    }
}

// ============================================
// CAR CLASS (Inheritance)
// ============================================
class Car extends Vehicle {
    public Car(String regNo, String color) {
        super(regNo, color, VehicleType.CAR);
    }
    
    @Override
    public double calculateFee(int hours) {
        return hours * 50.0;
    }
}

// ============================================
// BIKE CLASS (Inheritance)
// ============================================
class Bike extends Vehicle {
    public Bike(String regNo, String color) {
        super(regNo, color, VehicleType.BIKE);
    }
    
    @Override
    public double calculateFee(int hours) {
        return hours * 20.0;
    }
}

// ============================================
// TRUCK CLASS (Inheritance)
// ============================================
class Truck extends Vehicle {
    public Truck(String regNo, String color) {
        super(regNo, color, VehicleType.TRUCK);
    }
    
    @Override
    public double calculateFee(int hours) {
        return hours * 100.0;
    }
}

// ============================================
// PARKING SLOT CLASS
// ============================================
class ParkingSlot {
    private int slotNumber;
    private VehicleType type;
    private boolean isOccupied;
    private Vehicle parkedVehicle;
    
    public ParkingSlot(int slotNumber, VehicleType type) {
        this.slotNumber = slotNumber;
        this.type = type;
        this.isOccupied = false;
    }
    
    public boolean parkVehicle(Vehicle vehicle) {
        if (!isOccupied && vehicle.getType() == type) {
            this.parkedVehicle = vehicle;
            this.isOccupied = true;
            return true;
        }
        return false;
    }
    
    public Vehicle releaseVehicle() {
        if (isOccupied) {
            Vehicle v = parkedVehicle;
            parkedVehicle = null;
            isOccupied = false;
            return v;
        }
        return null;
    }
    
    // Getters
    public int getSlotNumber() { return slotNumber; }
    public VehicleType getType() { return type; }
    public boolean isOccupied() { return isOccupied; }
    public Vehicle getVehicle() { return parkedVehicle; }
}

// ============================================
// PARKING LOT CLASS (Singleton Pattern)
// ============================================
class ParkingLot {
    // Singleton instance
    private static ParkingLot instance;
    
    private List<ParkingSlot> slots;
    private double totalRevenue;
    
    // Private constructor for Singleton
    private ParkingLot() {
        slots = new ArrayList<>();
        totalRevenue = 0;
        initializeSlots();
    }
    
    // Singleton getInstance method
    public static ParkingLot getInstance() {
        if (instance == null) {
            instance = new ParkingLot();
        }
        return instance;
    }
    
    private void initializeSlots() {
        // Create 6 parking slots
        slots.add(new ParkingSlot(1, VehicleType.CAR));
        slots.add(new ParkingSlot(2, VehicleType.CAR));
        slots.add(new ParkingSlot(3, VehicleType.BIKE));
        slots.add(new ParkingSlot(4, VehicleType.BIKE));
        slots.add(new ParkingSlot(5, VehicleType.TRUCK));
        slots.add(new ParkingSlot(6, VehicleType.TRUCK));
    }
    
    public ParkingSlot findAvailableSlot(VehicleType type) {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied() && slot.getType() == type) {
                return slot;
            }
        }
        return null;
    }
    
    public boolean parkVehicle(Vehicle vehicle) {
        ParkingSlot slot = findAvailableSlot(vehicle.getType());
        if (slot != null) {
            return slot.parkVehicle(vehicle);
        }
        return false;
    }
    
    public double releaseVehicle(String regNo, int hours) {
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied() && slot.getVehicle().getRegNo().equals(regNo)) {
                Vehicle vehicle = slot.releaseVehicle();
                double fee = vehicle.calculateFee(hours);
                totalRevenue += fee;
                return fee;
            }
        }
        return -1; // Vehicle not found
    }
    
    public void displayStatus() {
        System.out.println("\n=== PARKING STATUS ===");
        System.out.println("Total Revenue: ₹" + totalRevenue);
        
        int occupied = 0;
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied()) {
                occupied++;
                System.out.println("Slot " + slot.getSlotNumber() + 
                    ": " + slot.getVehicle().getRegNo() + 
                    " (" + slot.getType() + ")");
            } else {
                System.out.println("Slot " + slot.getSlotNumber() + 
                    ": EMPTY (" + slot.getType() + ")");
            }
        }
        System.out.println("Occupied: " + occupied + "/" + slots.size());
    }
}

// ============================================
// VEHICLE FACTORY (Factory Pattern)
// ============================================
class VehicleFactory {
    public static Vehicle createVehicle(String type, String regNo, String color) {
        switch (type.toUpperCase()) {
            case "CAR":
                return new Car(regNo, color);
            case "BIKE":
                return new Bike(regNo, color);
            case "TRUCK":
                return new Truck(regNo, color);
            default:
                return null;
        }
    }
}

// ============================================
// MAIN CLASS
// ============================================
public class SmartParkingSystem {
    
    public static void main(String[] args) {
        System.out.println("🚗 SMART PARKING SYSTEM");
        System.out.println("=======================\n");
        
        // Get Singleton instance
        ParkingLot parkingLot = ParkingLot.getInstance();
        Scanner scanner = new Scanner(System.in);
        
        boolean running = true;
        
        while (running) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Park Vehicle");
            System.out.println("2. Release Vehicle");
            System.out.println("3. View Status");
            System.out.println("4. Demo OOP Concepts");
            System.out.println("5. Exit");
            System.out.print("Choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    parkVehicleMenu(scanner, parkingLot);
                    break;
                    
                case 2:
                    releaseVehicleMenu(scanner, parkingLot);
                    break;
                    
                case 3:
                    parkingLot.displayStatus();
                    break;
                    
                case 4:
                    demonstrateOOP();
                    break;
                    
                case 5:
                    running = false;
                    System.out.println("Thank you for using our Parking System!");
                    break;
                    
                default:
                    System.out.println("Invalid choice!");
            }
        }
        
        scanner.close();
    }
    
    private static void parkVehicleMenu(Scanner scanner, ParkingLot parkingLot) {
        System.out.println("\n--- PARK VEHICLE ---");
        System.out.print("Enter vehicle type (CAR/BIKE/TRUCK): ");
        String type = scanner.nextLine();
        
        System.out.print("Enter registration number: ");
        String regNo = scanner.nextLine();
        
        System.out.print("Enter color: ");
        String color = scanner.nextLine();
        
        // Use Factory Pattern
        Vehicle vehicle = VehicleFactory.createVehicle(type, regNo, color);
        
        if (vehicle == null) {
            System.out.println("Invalid vehicle type!");
            return;
        }
        
        if (parkingLot.parkVehicle(vehicle)) {
            System.out.println("✅ Vehicle parked successfully!");
            vehicle.display();
        } else {
            System.out.println("❌ No available slot for " + type);
        }
    }
    
    private static void releaseVehicleMenu(Scanner scanner, ParkingLot parkingLot) {
        System.out.println("\n--- RELEASE VEHICLE ---");
        System.out.print("Enter registration number: ");
        String regNo = scanner.nextLine();
        
        System.out.print("Enter parked hours: ");
        int hours = scanner.nextInt();
        
        double fee = parkingLot.releaseVehicle(regNo, hours);
        
        if (fee >= 0) {
            System.out.println("✅ Vehicle released!");
            System.out.println("Parking fee: ₹" + fee);
        } else {
            System.out.println("❌ Vehicle not found!");
        }
    }
    
    private static void demonstrateOOP() {
        System.out.println("\n=== OOP CONCEPTS DEMONSTRATION ===");
        
        // 1. INHERITANCE
        System.out.println("\n1. INHERITANCE:");
        System.out.println("   Car, Bike, Truck extend Vehicle");
        
        Vehicle car = new Car("KA01AB1234", "Red");
        Vehicle bike = new Bike("KA02CD5678", "Black");
        Vehicle truck = new Truck("KA03EF9101", "Blue");
        
        System.out.println("   Created: " + car.getClass().getSimpleName());
        System.out.println("   Created: " + bike.getClass().getSimpleName());
        System.out.println("   Created: " + truck.getClass().getSimpleName());
        
        // 2. POLYMORPHISM
        System.out.println("\n2. POLYMORPHISM:");
        System.out.println("   Same method calculateFee() behaves differently:");
        
        System.out.println("   Car (3 hours): ₹" + car.calculateFee(3));
        System.out.println("   Bike (3 hours): ₹" + bike.calculateFee(3));
        System.out.println("   Truck (3 hours): ₹" + truck.calculateFee(3));
        
        // 3. ENCAPSULATION
        System.out.println("\n3. ENCAPSULATION:");
        System.out.println("   Private fields with public getters");
        System.out.println("   Car registration: " + car.getRegNo());
        System.out.println("   Car color: " + car.getColor());
        
        // 4. ABSTRACTION
        System.out.println("\n4. ABSTRACTION:");
        System.out.println("   Vehicle is abstract - cannot instantiate directly");
        System.out.println("   Abstract method calculateFee() must be implemented");
        
        // 5. FACTORY PATTERN
        System.out.println("\n5. FACTORY PATTERN:");
        Vehicle factoryCar = VehicleFactory.createVehicle("CAR", "FACT001", "White");
        System.out.println("   Factory created: " + factoryCar.getClass().getSimpleName());
        
        // 6. SINGLETON PATTERN
        System.out.println("\n6. SINGLETON PATTERN:");
        ParkingLot lot1 = ParkingLot.getInstance();
        ParkingLot lot2 = ParkingLot.getInstance();
        System.out.println("   Both references same? " + (lot1 == lot2));
        
        System.out.println("\n✅ All OOP concepts demonstrated!");
    }
}
import java.util.*;

class Edge {
    String target;
    int distance;

    Edge(String target, int distance) {
        this.target = target;
        this.distance = distance;
    }
}

class Node {
    String name;
    int distance;

    Node(String name, int distance) {
        this.name = name;
        this.distance = distance;
    }
}

class Appointment {
    String patientName, doctor, hospital, date, time;

    Appointment(String p, String d, String h, String date, String time) {
        this.patientName = p;
        this.doctor = d;
        this.hospital = h;
        this.date = date;
        this.time = time;
    }

    void display() {
        System.out.println("\n📅 Appointment Confirmed:");
        System.out.println("Patient: " + patientName);
        System.out.println("Doctor: " + doctor);
        System.out.println("Hospital: " + hospital);
        System.out.println("Date: " + date);
        System.out.println("Time: " + time);
    }
}

public class HospitalSystem {

    private Map<String, List<Edge>> cityMap = new HashMap<>();
    private Map<String, List<String>> hospitals = new HashMap<>();
    private List<Appointment> appointments = new ArrayList<>();

    // Add roads
    public void addRoad(String from, String to, int distance) {
        cityMap.putIfAbsent(from, new ArrayList<>());
        cityMap.putIfAbsent(to, new ArrayList<>());

        cityMap.get(from).add(new Edge(to, distance));
        cityMap.get(to).add(new Edge(from, distance));
    }

    // Add hospitals
    public void addHospital(String name, List<String> doctors) {
        hospitals.put(name, doctors);
    }

    // Appointment Booking
    public void bookAppointment(Scanner sc) {

        System.out.println("\n🏥 Available Hospitals:");
        for (String h : hospitals.keySet()) {
            System.out.println("- " + h);
        }

        System.out.print("Enter Hospital: ");
        String hospital = sc.nextLine();

        if (!hospitals.containsKey(hospital)) {
            System.out.println("❌ Invalid hospital!");
            return;
        }

        System.out.println("👨‍⚕️ Doctors:");
        for (String d : hospitals.get(hospital)) {
            System.out.println("- " + d);
        }

        System.out.print("Enter Doctor: ");
        String doctor = sc.nextLine();

        System.out.print("Enter Patient Name: ");
        String patient = sc.nextLine();

        System.out.print("Enter Date (DD-MM-YYYY): ");
        String date = sc.nextLine();

        System.out.print("Enter Time (HH:MM): ");
        String time = sc.nextLine();

        Appointment appt = new Appointment(patient, doctor, hospital, date, time);
        appointments.add(appt);

        System.out.println("✅ Appointment Booked!");
        appt.display();
    }

    // Emergency Route using Dijkstra
    public void findNearestHospital(String source) {

        if (!cityMap.containsKey(source)) {
            System.out.println("❌ Invalid location!");
            return;
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        for (String loc : cityMap.keySet()) {
            dist.put(loc, Integer.MAX_VALUE);
        }

        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        dist.put(source, 0);
        pq.add(new Node(source, 0));

        String nearest = null;

        while (!pq.isEmpty()) {
            Node current = pq.poll();

            if (hospitals.containsKey(current.name)) {
                nearest = current.name;
                break;
            }

            for (Edge e : cityMap.get(current.name)) {
                int newDist = dist.get(current.name) + e.distance;

                if (newDist < dist.get(e.target)) {
                    dist.put(e.target, newDist);
                    parent.put(e.target, current.name);
                    pq.add(new Node(e.target, newDist));
                }
            }
        }

        if (nearest == null) {
            System.out.println("No hospital reachable!");
            return;
        }

        List<String> path = new ArrayList<>();
        String step = nearest;

        while (step != null) {
            path.add(step);
            step = parent.get(step);
        }

        Collections.reverse(path);

        System.out.println("\n🚑 Nearest Hospital: " + nearest);
        System.out.println("📏 Distance: " + dist.get(nearest) + " km");
        System.out.println("📍 Route: " + String.join(" → ", path));
    }

    // Delhi Data
    public void createData() {

        // Roads (Delhi areas)
        addRoad("Dwarka", "Janakpuri", 5);
        addRoad("Janakpuri", "Rajouri Garden", 4);
        addRoad("Rajouri Garden", "Karol Bagh", 6);
        addRoad("Karol Bagh", "Connaught Place", 3);
        addRoad("Connaught Place", "AIIMS", 7);
        addRoad("AIIMS", "Lajpat Nagar", 4);
        addRoad("Lajpat Nagar", "Saket", 5);

        // Hospitals
        addRoad("Karol Bagh", "BLK Hospital", 2);
        addRoad("AIIMS", "AIIMS Hospital", 1);
        addRoad("Saket", "Max Hospital", 2);

        addHospital("BLK Hospital", Arrays.asList("Dr. Sharma", "Dr. Mehta"));
        addHospital("AIIMS Hospital", Arrays.asList("Dr. Reddy", "Dr. Gupta"));
        addHospital("Max Hospital", Arrays.asList("Dr. Verma", "Dr. Khan"));
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        HospitalSystem system = new HospitalSystem();
        system.createData();

        while (true) {
            System.out.println("\n🏥 Delhi Hospital System");
            System.out.println("1. Book Appointment");
            System.out.println("2. Emergency Route");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    system.bookAppointment(sc);
                    break;

                case 2:
                    System.out.println("\n📍 Available Locations:");
                    for (String loc : system.cityMap.keySet()) {
                        System.out.println("- " + loc);
                    }

                    System.out.print("Enter Your Location: ");
                    String loc = sc.nextLine();
                    system.findNearestHospital(loc);
                    break;

                case 3:
                    System.out.println("Exiting...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
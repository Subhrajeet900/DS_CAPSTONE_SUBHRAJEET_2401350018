import java.util.*;

/*
 * Student Name: Subhrajeet
 * Roll Number: 2401350018
 * Project: Hospital Management System
 */

// -----------------------------
// PATIENT CLASS
// -----------------------------
class Patient {
    int id;
    String name;
    int age;
    int severity; 

    Patient(int id, String name, int age, int severity) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.severity = severity;
    }
}

// -----------------------------
// DOCTOR SLOT (Linked List Node)
// -----------------------------
class DoctorSlot {
    int slotId;
    String startTime;
    String endTime;
    boolean isBooked; 
    DoctorSlot next;

    DoctorSlot(int slotId, String start, String end) {
        this.slotId = slotId;
        this.startTime = start;
        this.endTime = end;
        this.isBooked = false;
        next = null;
    }
}

// -----------------------------
// DOCTOR SCHEDULE (SINGLY LINKED LIST)
// -----------------------------
class DoctorSchedule {
    DoctorSlot head;

    void addSlot(int slotId, String start, String end) {
        DoctorSlot newSlot = new DoctorSlot(slotId, start, end);

        if (head == null) {
            head = newSlot;
            return;
        }
        DoctorSlot temp = head;
        while (temp.next != null) temp = temp.next;
        temp.next = newSlot;
    }

    // Display schedule -> O(k)
    void showSchedule() {
        DoctorSlot temp = head;
        while (temp != null) {
            System.out.println("SlotID: " + temp.slotId + " | " +
                    temp.startTime + "-" + temp.endTime +
                    " | Booked: " + temp.isBooked);
            temp = temp.next;
        }
    }

    // Find first free slot -> O(k)
    DoctorSlot getNextFreeSlot() {
        DoctorSlot temp = head;
        while (temp != null) {
            if (!temp.isBooked) return temp;
            temp = temp.next;
        }
        return null;
    }
}

// -----------------------------
// CIRCULAR QUEUE FOR ROUTINE APPOINTMENTS
// -----------------------------
class CircularQueue {
    int front = -1, rear = -1;
    int size;
    int[] arr; // stores patient IDs

    CircularQueue(int size) {
        this.size = size;
        arr = new int[size];
    }

    // Enqueue -> O(1)
    boolean enqueue(int patientId) {
        if ((rear + 1) % size == front) {
            System.out.println("Queue Overflow!");
            return false;
        }
        if (front == -1) front = 0;

        rear = (rear + 1) % size;
        arr[rear] = patientId;
        return true;
    }

    // Dequeue -> O(1)
    Integer dequeue() {
        if (front == -1) {
            System.out.println("Queue Underflow!");
            return null;
        }
        int val = arr[front];

        if (front == rear) front = rear = -1;
        else front = (front + 1) % size;

        return val;
    }

    Integer peek() {
        if (front == -1) return null;
        return arr[front];
    }
}

// -----------------------------
// MIN HEAP FOR EMERGENCY TRIAGE
// -----------------------------
class MinHeapEmergency {
    ArrayList<Patient> heap = new ArrayList<>();

    // Insert -> O(log n)
    void insert(Patient p) {
        heap.add(p);
        int index = heap.size() - 1;

        // Bubble up
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (heap.get(index).severity < heap.get(parent).severity) {
                Collections.swap(heap, index, parent);
                index = parent;
            } else break;
        }
    }

    // Extract-min -> O(log n)
    Patient pop() {
        if (heap.size() == 0) return null;

        Patient root = heap.get(0);
        Patient last = heap.remove(heap.size() - 1);

        if (heap.size() == 0) return root;

        heap.set(0, last);
        heapify(0);

        return root;
    }

    void heapify(int i) {
        int smallest = i;
        int left = 2 * i + 1, right = 2 * i + 2;

        if (left < heap.size() && heap.get(left).severity < heap.get(smallest).severity)
            smallest = left;

        if (right < heap.size() && heap.get(right).severity < heap.get(smallest).severity)
            smallest = right;

        if (smallest != i) {
            Collections.swap(heap, i, smallest);
            heapify(smallest);
        }
    }
}

// -----------------------------
// HASH TABLE FOR PATIENT INDEX
// -----------------------------
class PatientHashTable {
    int buckets = 10;
    LinkedList<Patient>[] table;

    @SuppressWarnings("unchecked")
    PatientHashTable() {
        table = new LinkedList[buckets];
        for (int i = 0; i < buckets; i++)
            table[i] = new LinkedList<>();
    }

    int hash(int id) {
        return id % buckets;
    }

    // Insert/Update -> O(1)
    void upsert(Patient p) {
        int idx = hash(p.id);
        for (Patient existing : table[idx]) {
            if (existing.id == p.id) {
                existing.name = p.name;
                existing.age = p.age;
                existing.severity = p.severity;
                return;
            }
        }
        table[idx].add(p);
    }

    // Search -> O(1)
    Patient get(int id) {
        int idx = hash(id);
        for (Patient p : table[idx])
            if (p.id == id) return p;
        return null;
    }
}

// -----------------------------
// STACK FOR UNDO
// -----------------------------
class ActionLogStack {
    Stack<String> stack = new Stack<>();

    void push(String action) {
        stack.push(action);
    }

    String pop() {
        if (stack.isEmpty()) return null;
        return stack.pop();
    }
}

// -----------------------------
// MAIN HOSPITAL SYSTEM
// -----------------------------
class HospitalSystem {
    Scanner sc = new Scanner(System.in);

    PatientHashTable patientTable = new PatientHashTable();
    DoctorSchedule doctorSchedule = new DoctorSchedule();
    CircularQueue routineQueue = new CircularQueue(10);
    MinHeapEmergency emergencyQueue = new MinHeapEmergency();
    ActionLogStack undoStack = new ActionLogStack();

    // Register Patient
    void registerPatient() {
        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();

        Patient p = new Patient(id, name, age, 999);
        patientTable.upsert(p);

        undoStack.push("REGISTER:" + id);

        System.out.println(">> Patient Registered Successfully!");
    }

    // Add Doctor Slot
    void addDoctorSlot() {
        System.out.print("Slot ID: ");
        int slotId = sc.nextInt();
        sc.nextLine();

        System.out.print("Start time: ");
        String start = sc.nextLine();

        System.out.print("End time: ");
        String end = sc.nextLine();

        doctorSchedule.addSlot(slotId, start, end);
        undoStack.push("ADDSLOT:" + slotId);

        System.out.println(">> Slot added!");
    }

    // Book Routine Appointment
    void bookRoutine() {
        System.out.print("Patient ID: ");
        int id = sc.nextInt();

        Patient p = patientTable.get(id);
        if (p == null) {
            System.out.println(">> Patient not found!");
            return;
        }

        DoctorSlot freeSlot = doctorSchedule.getNextFreeSlot();
        if (freeSlot == null) {
            System.out.println(">> No free slots!");
            return;
        }

        freeSlot.isBooked = true;
        routineQueue.enqueue(id);

        undoStack.push("BOOK:" + id);
        System.out.println(">> Routine appointment booked for " + p.name + "!");
    }

    // Add Emergency
    void addEmergency() {
        System.out.print("Patient ID: ");
        int id = sc.nextInt();

        System.out.print("Severity (LOW = 1, HIGH = 10): ");
        int sev = sc.nextInt();

        Patient p = patientTable.get(id);
        if (p == null) {
            System.out.println(">> Patient not registered!");
            return;
        }

        p.severity = sev;
        emergencyQueue.insert(p);

        undoStack.push("EMERGENCY:" + id);
        System.out.println(">> Emergency patient added to Triage!");
    }

    // Serve Next Patient
    void serveNext() {
        Patient p = null;

        // Emergency first
        Patient em = emergencyQueue.pop();
        if (em != null) {
            p = em;
            System.out.println(">> SERVING EMERGENCY PATIENT: " + p.name);
        } else {
            Integer id = routineQueue.dequeue();
            if (id != null) {
                p = patientTable.get(id);
                System.out.println(">> SERVING ROUTINE PATIENT: " + p.name);
            }
        }

        if (p != null)
            undoStack.push("SERVE:" + p.id);
        else 
            System.out.println(">> No patients in waiting.");
    }

    // Undo last action
    void undoLast() {
        String action = undoStack.pop();
        if (action == null) {
            System.out.println(">> Nothing to undo!");
            return;
        }

        System.out.println(">> Undoing: " + action);
    }

    // Reports
    void showReports() {
        System.out.println("\n---- Doctor Schedule ----");
        doctorSchedule.showSchedule();

        System.out.println("---- Waiting Queue ----");
        System.out.println("Next routine patient ID: " + routineQueue.peek());
    }

    // MAIN MENU
    void start() {
        System.out.println("=========================================");
        System.out.println("   HOSPITAL MANAGEMENT SYSTEM (Java)");
        System.out.println("   Developed by: Subhrajeet");
        System.out.println("   Roll Number:  2401350018");
        System.out.println("=========================================");

        while (true) {
            System.out.println("\n===== SYSTEM MENU =====");
            System.out.println("1. Register Patient");
            System.out.println("2. Add Doctor Slot");
            System.out.println("3. Book Routine Appointment");
            System.out.println("4. Emergency Entry");
            System.out.println("5. Serve Next Patient");
            System.out.println("6. Undo Last Action");
            System.out.println("7. Reports");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> addDoctorSlot();
                case 3 -> bookRoutine();
                case 4 -> addEmergency();
                case 5 -> serveNext();
                case 6 -> undoLast();
                case 7 -> showReports();
                case 0 -> {
                    System.out.println("System Terminated.");
                    return;
                }
                default -> System.out.println("Invalid Option!");
            }
        }
    }
}

// MAIN
public class HospitalApp {
    public static void main(String[] args) {
        HospitalSystem system = new HospitalSystem();
        system.start();
    }
}

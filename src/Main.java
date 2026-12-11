public class Main {
    public static void main(String[] args) {
        PatientList patients = new PatientList();

        boolean loadedPatients = patients.importFromFile("patients.csv");
        boolean loadedPrescriptions = patients.importPrescriptionsFromFile("prescriptions.csv");
        boolean loadedInteractions = patients.importContraindicationsFromFile("interactions.csv");

        System.out.println("Patients loaded:      " + loadedPatients);
        System.out.println("Prescriptions loaded: " + loadedPrescriptions);
        System.out.println("Interactions loaded:  " + loadedInteractions);
        System.out.println("--------------------------------------------------");


        PatientList.Iterator iter = patients.new Iterator();
        Patient p;
        while ((p = iter.next()) != null) {
            PrescriptionList rxList = p.getPrescriptionList();
            rxList.init();
            if (rxList.next() != null) {
                PatientID id = p.getPatientID();
                System.out.println("Sample Patient: " + id);

                String[] conflicts = patients.getPatientContraindications(id);
                System.out.println("Active Contraindications (" + conflicts.length + "):");
                for (int i = 0; i < conflicts.length; i++) {
                    System.out.println("  - " + conflicts[i]);
                }

                String proposedDrug = "hexapine";
                boolean hasConflict = patients.checkDrugInteraction(id, proposedDrug);
                System.out.println("Conflict if prescribing " + proposedDrug + "? " + hasConflict);
                break;
            }
        }


        ContraindicationTable hash1 = new ContraindicationTable(503, 1);
        hash1.importFromFile("interactions.csv");

        ContraindicationTable hash2 = new ContraindicationTable(503, 2);
        hash2.importFromFile("interactions.csv");

        System.out.println("\n--- Hash Function Comparison (Table Size 503) ---");
        System.out.println("Hash 1 (Sum of Bytes) Collisions: " + hash1.getCollisionCount());
        System.out.println("Hash 2 (Polynomial)   Collisions: " + hash2.getCollisionCount());
    }
}
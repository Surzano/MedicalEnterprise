import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Patient implements TreeObject {
    private PatientID id;
    private PrescriptionList prescriptions;

    public Patient(PatientID id) {
        this.id = id;
        this.prescriptions = new PrescriptionList();
    }

    public PatientID getPatientID() {
        return this.id;
    }


    @Override
    public TreeKey getKey() {
        return this.id;
    }

    public PrescriptionList getPrescriptionList() {
        return prescriptions;
    }

    private static long differenceInDays(LocalDate date1, LocalDate date2) {
        return Math.abs(ChronoUnit.DAYS.between(date1, date2));
    }


    public String[] getCurrentContraindications(ContraindicationTable table) {
        if (table == null) {
            return new String[0];
        }

        String[] temp = new String[64];
        int count = 0;
        LocalDate today = LocalDate.now();

        prescriptions.init();
        Prescriptions rx;
        while ((rx = prescriptions.next()) != null) {
            // PrescriptionList is sorted newest-first, so stop once > 1 year old
            if (differenceInDays(rx.getDateOfIssue(), today) > 365) {
                break;
            }

            String[] conflicts = table.getContraindications(rx.getMedicineName());
            for (int i = 0; i < conflicts.length; i++) {
                boolean alreadyAdded = false;
                for (int j = 0; j < count; j++) {
                    if (temp[j].equalsIgnoreCase(conflicts[i])) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded) {
                    if (count == temp.length) {
                        String[] expanded = new String[temp.length * 2];
                        for (int k = 0; k < count; k++) {
                            expanded[k] = temp[k];
                        }
                        temp = expanded;
                    }
                    temp[count++] = conflicts[i];
                }
            }
        }

        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }


    public boolean hasContraindication(String proposedMedicine, ContraindicationTable table) {
        if (proposedMedicine == null || table == null) {
            return false;
        }
        String target = proposedMedicine.trim().toLowerCase();
        String[] currentConflicts = getCurrentContraindications(table);

        for (int i = 0; i < currentConflicts.length; i++) {
            if (currentConflicts[i].equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    public String toCSV() {
        return this.id.getNm().fullName() + ", " + this.id.getDob().toString();
    }

    @Override
    public String toString() {
        return "Patient: " + this.id.toString();
    }

    public static Patient makePatient(String line) {
        try {
            String[] fields = line.split(",");
            if (fields.length < 3) {
                throw new IllegalArgumentException("Patient must have at least 3 columns");
            }

            String lastName = fields[0].trim();
            String firstName = fields[1].trim();
            String dobString = fields[2].trim();

            if (firstName.isEmpty() || lastName.isEmpty() || dobString.isEmpty()) {
                throw new IllegalArgumentException("Fields must not be empty");
            }

            LocalDate dob = LocalDate.parse(dobString);

            Name patientNM = new Name(firstName, lastName);
            PatientID newId = new PatientID(patientNM, dob);
            return new Patient(newId);

        } catch (Exception e) {
            return null;
        }
    }
}
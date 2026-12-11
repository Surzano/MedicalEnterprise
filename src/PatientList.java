import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;

public class PatientList {

    private BinarySearchTree patients;
    private ContraindicationTable contraindications;

    public PatientList() {
        patients = new BinarySearchTree();
        contraindications = new ContraindicationTable(503, 2);
    }

    public boolean addPatient(Patient p) {
        if (p == null) {
            return false;
        }
        patients.add(p);
        return true;
    }

    public boolean add(Patient p) {
        return addPatient(p);
    }

    public Patient find(PatientID id) {
        return patients.find(id);
    }

    public Patient LinearSearch(PatientID id) {
        PatientList.Iterator iter = this.new Iterator();
        Patient p;
        while ((p = iter.next()) != null) {
            if (p.getPatientID().compareTo(id) == 0) {
                return p;
            }
        }
        return null;
    }

    public boolean saveToFile(String filename) {
        boolean result = true;
        File file = new File(filename);

        try (FileWriter writer = new FileWriter(file)) {
            PatientList.Iterator iter = this.new Iterator();
            Patient p;
            while ((p = iter.next()) != null) {
                writer.write(p.toCSV() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            result = false;
        }
        return result;
    }

    public boolean importFromFile(String filename) {
        boolean result = true;
        File file = new File(filename);

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                Patient p = Patient.makePatient(line);
                if (p != null) {
                    patients.add(p);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            result = false;
        }
        return result;
    }

    public boolean importPrescriptionsFromFile(String filename) {
        boolean result = true;
        File file = new File(filename);

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] tokens = line.split(",");
                if (tokens.length < 6) {
                    continue;
                }

                try {
                    PatientID id;
                    if (tokens.length == 7) {
                        // last_name, first_name, dob, med_name, issue_date, dosage, prescriber
                        Name nm = new Name(tokens[1].trim(), tokens[0].trim());
                        LocalDate dob = LocalDate.parse(tokens[2].trim());
                        id = new PatientID(nm, dob);
                    } else {
                        String[] nameParts = tokens[0].trim().split("\\s+");
                        if (nameParts.length < 2) {
                            continue;
                        }
                        Name nm = new Name(nameParts[0], nameParts[1]);
                        LocalDate dob = LocalDate.parse(tokens[1].trim());
                        id = new PatientID(nm, dob);
                    }

                    Patient patient = this.find(id);
                    Prescriptions rx = Prescriptions.makePrescription(line);

                    if (patient != null && rx != null) {
                        patient.getPrescriptionList().add(rx);
                    }
                } catch (Exception e) {
                    // Skip malformed lines safely
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            result = false;
        }
        return result;
    }



    public boolean importContraindicationsFromFile(String filename) {
        return contraindications.importFromFile(filename);
    }

    public String[] getPatientContraindications(PatientID id) {
        Patient p = this.find(id);
        if (p == null) {
            return new String[0];
        }
        return p.getCurrentContraindications(contraindications);
    }

    public boolean checkDrugInteraction(PatientID id, String proposedMedicine) {
        Patient p = this.find(id);
        if (p == null) {
            return false;
        }
        return p.hasContraindication(proposedMedicine, contraindications);
    }


    public class Iterator {
        private BinarySearchTree.Iterator treeIter;

        public Iterator() {
            treeIter = patients.new Iterator();
        }

        public Patient next() {
            TreeObject obj = treeIter.next();
            if (obj == null) {
                return null;
            }
            return (Patient) obj;
        }
    }
}
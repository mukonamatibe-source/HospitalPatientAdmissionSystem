import org.junit.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class HospitalSystemTest {

  
    public void setUp() {
        // Clear state before each test if needed
    }


    public void testRegisterPatient() {
        boolean success = HospitalSystem.registerPatientData("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        assertTrue("Patient should register successfully", success);
    }

    
    public void testPreventDuplicatePatientIDs() {
        HospitalSystem.registerPatientData("P002", "Jane", "Smith", 25, "Female", "Cold", PatientCategory.OUTPATIENT);
        boolean duplicate = HospitalSystem.registerPatientData("P002", "Bob", "Brown", 40, "Male", "Cough", PatientCategory.OUTPATIENT);
        assertFalse("Should prevent duplicate Patient IDs", duplicate);
    }

    
    public void testSearchPatient() {
        HospitalSystem.registerPatientData("P003", "Alice", "Johnson", 22, "Female", "Injury", PatientCategory.EMERGENCY);
        Patient p = HospitalSystem.findPatientById("P003");
        assertNotNull("Patient should be found", p);
        assertEquals("Alice", p.getFirstName());
    }

   
    public void testAllocateAndReleaseBed() {
        HospitalSystem.registerPatientData("P004", "Charlie", "Brown", 35, "Male", "Surgery", PatientCategory.INPATIENT);
        boolean allocated = HospitalSystem.allocateBedToPatient("P004", "B01");
        assertTrue("Inpatient should successfully get a bed", allocated);

        boolean released = HospitalSystem.releaseBedForPatient("P004");
        assertTrue("Bed should be released successfully", released);
    }

    private void assertTrue(String bed_should_be_released_successfully, boolean released) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private void assertNotNull(String patient_should_be_found, Patient p) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private void assertFalse(String should_prevent_duplicate_Patient_IDs, boolean duplicate) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
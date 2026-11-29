import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Emy Khalil
 */
public class FileHandler {
    private final String employeeFilePath;
    private final String departmentFilePath;

    public FileHandler() {
        this.employeeFilePath = "employees.csv";
        this.departmentFilePath = "departments.csv";
    }

    // save employees from list to csv file
    public void saveEmployees(List<Employee> employees) {
        Path path = Path.of(employeeFilePath);
        try {
            if (path.getParent() != null) { // creates any missing parent directories for path without throwing error
                Files.createDirectories(path.getParent());
            }
            // if we have the file
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("type,id,fullName,age,departmentId,departmentName,position,basicSalary,bonus,hourlyRate,hoursWorked");
                writer.newLine(); // write column headers

                for (Employee emp : employees) {
                    if (emp == null) {
                        continue;
                    }
                    Department dept = emp.getDepartment();
                    int deptId = 0;
                    String deptName = "";

                    if (dept != null) { // mawgod
                        deptId = dept.getDepartmentId();
                        deptName = dept.getDepartmentName();
                    }
                    String row;
                    if (emp instanceof FullTimeEmployee ft) {
                        // escapeCsv is a helper function used to protect text values in csv (so it doesnt mix up commas)
                        row = "FULL_TIME" + "," + ft.getId() + "," + escapeCsv(ft.getFullName()) + "," + ft.getAge() + ","
                                + deptId + "," + escapeCsv(deptName) + "," + escapeCsv(ft.getPosition()) + "," + ft.getBasicSalary() + ","
                                + ft.getBonus() + "," + "0" + "," + "0";

                    } else if (emp instanceof PartTimeEmployee pt) {
                        row = "PART_TIME" + "," + pt.getId() + "," + escapeCsv(pt.getFullName()) + "," + pt.getAge() + "," + deptId + ","
                                + escapeCsv(deptName) + "," + escapeCsv(pt.getPosition()) + "," + "0" + "," + "0" + "," + pt.getHourlyRate() + "," + pt.getHoursWorked();
                    } else {
                        continue; // if null
                    }

                    writer.write(row);
                    writer.newLine(); // write next
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving employees: " + e.getMessage());
        }
    }

    // load employees from csv file to list and return it
    public List<Employee> loadEmployees() {
        List<Employee> employees = new ArrayList<>(); // make the list to append to then return at end
        Path path = Path.of(employeeFilePath);
        if (!Files.exists(path)) {
            System.out.println("No employee file found yet. Starting with an empty list.");
            return employees;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(employeeFilePath, StandardCharsets.UTF_8))) {
            String header = reader.readLine(); // Skip the header row
            if (header == null) {
                return employees;
            }
            String row; // actual rows
            int rowNumber = 1;
            while ((row = reader.readLine()) != null) { // tol mahna mawasalnash lel akher
                rowNumber++; // tracks row number for error messages
                String cleanedRow = stripBom(row); // removes any BOM char to avoid read issues
                if (cleanedRow.isBlank()) {
                    continue;
                }
                try {
                    List<String> parsed = parseCsvLine(cleanedRow);

                    // Check that the row contains exactly 11 columns
                    if (parsed.size() != 11) {
                        System.err.println("Skipping malformed employee row " + rowNumber + ": expected 11 columns, got " + parsed.size());
                        continue;
                    }

                    String[] parts = parsed.toArray(new String[0]);
                    // n3araf kol haga
                    String type = parts[0].trim();
                    int id = Integer.parseInt(parts[1].trim()); // from string to int
                    String fullName = parts[2].trim();
                    int age = Integer.parseInt(parts[3].trim()); // from string to int
                    int deptId = Integer.parseInt(parts[4].trim()); // from string to int
                    String deptName = parts[5].trim();
                    String position = parts[6].trim();

                    if (age <= 0) {
                        System.err.println("Skipping employee row " + rowNumber + ": invalid age " + age);
                        continue;
                    }
                    if (deptId < 0) {
                        System.err.println("Skipping employee row " + rowNumber + ": negative department ID " + deptId);
                        continue;
                    }

                    // do dept object to pass to employee constructor
                    Department dept = (deptId != 0 || !deptName.isEmpty())
                            ? new Department(deptId, deptName)
                            : null;

                    if ("FULL_TIME".equals(type)) { // checking type
                        double basicSalary = Double.parseDouble(parts[7].trim()); // basic salary from string to double
                        double bonus = Double.parseDouble(parts[8].trim()); // bonus from string to double
                        if (basicSalary < 0 || bonus < 0) {
                            System.err.println("Skipping employee row " + rowNumber + ": negative salary or bonus");
                            continue;
                        }
                        // append to list the new obj
                        employees.add(new FullTimeEmployee(id, fullName, age, dept, position, basicSalary, bonus));
                    } else if ("PART_TIME".equals(type)) {
                        double hourlyRate = Double.parseDouble(parts[9].trim());
                        double hoursWorked = Double.parseDouble(parts[10].trim());
                        if (hourlyRate < 0 || hoursWorked < 0) {
                            System.err.println("Skipping employee row " + rowNumber + ": negative hourly rate or hours worked");
                            continue;
                        }
                        employees.add(new PartTimeEmployee(id, fullName, age, dept, position, hourlyRate, hoursWorked));
                    } else {
                        System.err.println("Skipping employee row " + rowNumber + ": unknown type '" + type + "'");
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Skipping malformed employee row " + rowNumber + ": invalid number format (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading employees file: " + e.getMessage());
        }
        return employees;
    }

    // save department from list to csv
    public void saveDepartments(List<Department> departments) {
        Path path = Path.of(departmentFilePath);
        try {
            if (path.getParent() != null) { // creates any missing parent directories for path without throwing error
                Files.createDirectories(path.getParent());
            }
            // if we have the file
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("departmentId,departmentName");
                writer.newLine(); // write column headers

                for (Department dept : departments) {
                    if (dept != null) { // law mawgod
                        writer.write(dept.getDepartmentId() + "," + escapeCsv(dept.getDepartmentName()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) { // putting the catch outside of both trys will lead here
            System.err.println("Error saving departments: " + e.getMessage());
        }
    }

    // from csv to list
    public List<Department> loadDepartments() {
        List<Department> departments = new ArrayList<>();
        Path path = Path.of(departmentFilePath);
        if (!Files.exists(path)) {
            System.out.println("No department file found yet. Starting with an empty list.");
            return departments;
        }
        // read from file
        try (BufferedReader reader = new BufferedReader(new FileReader(departmentFilePath, StandardCharsets.UTF_8))) {
            String header = reader.readLine(); // Skip the header row
            if (header == null) {
                return departments;
            }
            String row; // actual rows
            int rowNumber = 1;
            while ((row = reader.readLine()) != null) { // tol mahna mawasalnash lel akher
                rowNumber++;
                String cleanedRow = stripBom(row);
                if (cleanedRow.isBlank()) {
                    continue;
                }
                try {
                    // awl haga create object of departments then append to list
                    List<String> parsed = parseCsvLine(cleanedRow);
                    if (parsed.size() != 2) { // make sure we have 2 columns
                        System.err.println("Skipping malformed department row " + rowNumber + ": expected 2 columns, got " + parsed.size());
                        continue;
                    }
                    String[] parts = parsed.toArray(new String[0]);
                    int deptid = Integer.parseInt(parts[0].trim());
                    String deptname = parts[1].trim();
                    if (deptid < 0) {
                        System.err.println("Skipping department row " + rowNumber + ": negative department ID " + deptid);
                        continue;
                    }
                    if (deptname.isEmpty()) {
                        System.err.println("Skipping department row " + rowNumber + ": department name cannot be empty.");
                        continue;
                    }
                    departments.add(new Department(deptid, deptname));
                } catch (NumberFormatException e) {
                    System.err.println("Skipping malformed department row " + rowNumber + ": invalid department ID (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading departments file: " + e.getMessage());
        }
        return departments;
    }

    // removes an invisible Byte Order Mark character from the beginning of row
    private String stripBom(String value) {
        if (value != null && !value.isEmpty() && value.charAt(0) == '\uFEFF') {
            return value.substring(1);
        }
        return value;
    }

    // Helper function to protect text values in CSV
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        // Replace any quotation mark inside the text with two quotation marks
        String escaped = value.replace("\"", "\"\"");

        // Always surround the text with quotation marks
        return "\"" + escaped + "\"";
    }

    // helper function to split csv row while keeping quoted commas intact
    private List<String> parseCsvLine(String row) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < row.length() && row.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
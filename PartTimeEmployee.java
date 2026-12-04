package lab7;
public class PartTimeEmployee extends Employee {

    private double hourlyRate;
    private double hoursWorked;

    public PartTimeEmployee(int id, String fullName, int age,
                            Department department, String position,
                            double hourlyRate, double hoursWorked) {

        super(id, fullName, age, department, position);

        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHourlyRate(double hourlyRate) {
        if (Double.isFinite(hourlyRate) && hourlyRate >= 0) {
            this.hourlyRate = hourlyRate;
        }
    }

    public void setHoursWorked(double hoursWorked) {
        if (Double.isFinite(hoursWorked) && hoursWorked >= 0) {
            this.hoursWorked = hoursWorked;
        }
    }

    @Override
    public double calculateSalary() {
        return hourlyRate * hoursWorked;
    }
}

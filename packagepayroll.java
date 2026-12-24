package payrollcore;

public interface CompensationView {
    double fetchPay();
    String buildSummaryLine();
    void printRecord();
}
package payrollcore;

public class SalaryRangeException extends Exception {
    public SalaryRangeException(String detail) {
        super(detail);
    }
}
package payrollcore;

public class StaffMember implements CompensationView {
    private final int code;
    private final String fullName;
    private final double monthlyPay;

    public StaffMember(int code, String fullName, double monthlyPay) throws SalaryRangeException {
        if (monthlyPay <= 0) {
            throw new SalaryRangeException("Monthly pay must be positive for " + fullName);
        }
        this.code = code;
        this.fullName = fullName;
        this.monthlyPay = monthlyPay;
    }

    @Override
    public double fetchPay() {
        return monthlyPay;
    }

    @Override
    public String buildSummaryLine() {
        return String.format("Code: %-5d | Full Name: %-18s | Pay: INR %.2f", code, fullName, monthlyPay);
    }

    @Override
    public void printRecord() {
        System.out.println(buildSummaryLine());
    }
}
import payrollcore.AuditWorker;
import payrollcore.SalaryRangeException;
import payrollcore.StaffMember;

import java.util.InputMismatchException;
import java.util.Scanner;

public class PayrollRunner {
    public static void main(String[] args) {
        try (Scanner reader = new Scanner(System.in)) {
            System.out.print("How many staff records? ");
            int count = reader.nextInt();

            if (count <= 0) {
                throw new IllegalArgumentException("Count must be at least 1.");
            }

            StaffMember[] roster = new StaffMember[count];

            for (int idx = 0; idx < count; idx++) {
                System.out.println("\nRecord #" + (idx + 1));
                System.out.print("Code: ");
                int code = reader.nextInt();
                reader.nextLine();

                System.out.print("Full Name: ");
                String fullName = reader.nextLine();

                System.out.print("Monthly Pay: ");
                double monthlyPay = reader.nextDouble();

                roster[idx] = new StaffMember(code, fullName, monthlyPay);
            }

            System.out.println("\n=== Concurrent Audit ===");
            Thread showTask = new Thread(new AuditWorker(roster, "SHOW"), "Viewer");
            Thread checkTask = new Thread(new AuditWorker(roster, "CHECK"), "Auditor");

            showTask.start();
            checkTask.start();

            showTask.join();
            checkTask.join();

            double sum = 0;
            for (StaffMember member : roster) {
                sum += member.fetchPay();
            }
            double meanPay = sum / count;

            System.out.println("\n=== Totals ===");
            System.out.println("Records Processed : " + count);
            System.out.printf("Mean Pay          : INR %.2f%n", meanPay);

        } catch (SalaryRangeException ex) {
            System.out.println("\nValidation failed: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            System.out.println("\nRange error: " + ex.getMessage());
        } catch (InputMismatchException ex) {
            System.out.println("\nParse error: Enter valid numbers for count, code, and pay.");
        } catch (InterruptedException ex) {
            System.out.println("\nConcurrency error: Worker interrupted.");
            Thread.currentThread().interrupt();
        }
    }
}
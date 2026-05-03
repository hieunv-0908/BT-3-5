package re.baitap_4_3;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) throws Exception {
        // Seed departments
        Department dept1 = new Department(null, "IT", "Hanoi", null);
        Department dept2 = new Department(null, "HR", "Ho Chi Minh", null);
        Department dept3 = new Department(null, "Finance", "Da Nang", null);

        departmentRepository.save(dept1);
        departmentRepository.save(dept2);
        departmentRepository.save(dept3);

        // Seed employees
        Employee emp1 = new Employee(null, "Nguyen Van A", 30, "avatar1.jpg", "Active", dept1);
        Employee emp2 = new Employee(null, "Tran Thi B", 25, "avatar2.jpg", "Active", dept2);
        Employee emp3 = new Employee(null, "Le Van C", 35, "avatar3.jpg", "Inactive", dept1);
        Employee emp4 = new Employee(null, "Pham Thi D", 28, "avatar4.jpg", "Active", dept3);

        employeeRepository.save(emp1);
        employeeRepository.save(emp2);
        employeeRepository.save(emp3);
        employeeRepository.save(emp4);
    }
}

package re.baitap_4_3.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.baitap_4_3.DepartmentRepository;
import re.baitap_4_3.Employee;
import re.baitap_4_3.EmployeeRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @GetMapping
    public String listEmployees(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "5") int size,
                                @RequestParam(defaultValue = "name") String sort,
                                @RequestParam(required = false) String name,
                                @RequestParam(required = false) Long departmentId,
                                @RequestParam(required = false) Integer minAge,
                                @RequestParam(required = false) Integer maxAge,
                                Model model) {
        Specification<Employee> spec = Specification.where((root, query, cb) -> cb.conjunction());

        if (name != null && !name.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        }
        if (departmentId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId));
        }
        if (minAge != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("age"), minAge));
        }
        if (maxAge != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("age"), maxAge));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);

        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("sort", sort);
        model.addAttribute("name", name);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("minAge", minAge);
        model.addAttribute("maxAge", maxAge);
        model.addAttribute("departments", departmentRepository.findAll());

        return "employees/list";
    }

    @GetMapping("/new")
    public String newEmployee(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", departmentRepository.findAll());
        return "employees/form";
    }

    @PostMapping
    public String saveEmployee(@ModelAttribute Employee employee,
                               @RequestParam("avatarFile") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        if (!file.isEmpty()) {
            try {
                byte[] bytes = file.getBytes();
                Path path = Paths.get("uploads/" + file.getOriginalFilename());
                Files.write(path, bytes);
                employee.setAvatar(path.toString());
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error", "Failed to upload avatar");
                return "redirect:/employees/new";
            }
        }
        employeeRepository.save(employee);
        redirectAttributes.addFlashAttribute("message", "Employee saved successfully");
        return "redirect:/employees";
    }
}

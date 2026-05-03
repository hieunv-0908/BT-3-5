package re.baitap_4_3.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.baitap_4_3.Department;
import re.baitap_4_3.DepartmentRepository;
import re.baitap_4_3.DepartmentService;
import re.baitap_4_3.EmployeeRepository;

import java.util.List;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public String listDepartments(Model model) {
        List<Department> departments = departmentRepository.findAll();
        model.addAttribute("departments", departments);
        return "departments/list";
    }

    @PostMapping("/{id}/delete")
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            int updatedCount = departmentService.deleteDepartmentAndUpdateEmployees(id);
            redirectAttributes.addFlashAttribute("message", "Department deleted and " + updatedCount + " employees updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete department: " + e.getMessage());
        }
        return "redirect:/departments";
    }
}

package com.example.demo.Controller;

import com.example.demo.entity.Employee;
import com.example.demo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/emp")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;


    @GetMapping("/welcome")
    public String welcome()
    {
        return  "Welcome to this non-secure end point";
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<Employee> getAllTheEMployee()
    {

        return  employeeService.getallEmployee();

    }

    @GetMapping("/{id}")
    public Employee getAllTheEMployee(@PathVariable("id") Long id)
    {

        return  employeeService.getEmployeeById(id);

    }

    @PostMapping("/employee")
    public Employee saveDepartment(
            @Valid @RequestBody Employee employee)
    {
        return employeeService.save(employee);
    }

//    // Update operation
//    @PutMapping("/employees/{id}")
//    public Employee
//    updateDepartment(@RequestBody Employee employee,
//                     @PathVariable("id") Long id)
//    {
//        return employeeService.updateEmployee(
//                employee, id);
//    }

    // Delete operation
    @DeleteMapping("/departments/{id}")
    public String deleteDepartmentById(@PathVariable("id")
                                       Long id)
    {
        employeeService.deleteDemployeeById(
                id);
        return "Deleted Successfully";
    }



}

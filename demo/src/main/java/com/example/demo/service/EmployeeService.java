package com.example.demo.service;


import com.example.demo.entity.Employee;
import com.example.demo.entity.UserInfo;
import com.example.demo.repository.EmployeRepository;
import com.example.demo.repository.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {


    @Autowired
    EmployeRepository employeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private UserInfoRepository repository;


    public List<Employee> getallEmployee()
    {
        return  employeRepository.findAll();
    }

    public Employee getEmployeeById(Long id)
    {
        return employeRepository.findById(id).get();
    }


    public Employee save(Employee employee) {
        System.out.println("Saving employee: " + employee.toString());
        System.out.println(employee.getEmail());
        System.out.println(employee.getUsername());
        System.out.println(employee.getPassword());
        return  employeRepository.save(employee);
    }

//    public Employee updateEmployee(Employee employee, Long id) {
//
//
//                Employee emp = employeRepository.findById(id).get();
//                emp.setId(employee.getId());
//                emp.setPassword(employee.getPassword());
//                emp.setUsername(employee.getUsername());
//                emp.setEmail(employee.getEmail());
//    return emp;
//    }

    public void deleteDemployeeById(Long id) {

        employeRepository.deleteById(id);
    }


    public String addUser(UserInfo userInfo) {
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        repository.save(userInfo);
        return "user added to system ";
    }
}

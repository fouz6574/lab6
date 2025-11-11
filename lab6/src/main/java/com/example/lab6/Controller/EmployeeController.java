package com.example.lab6.Controller;

import com.example.lab6.API.ApiResponse;
import com.example.lab6.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    @GetMapping("/get")
    public ResponseEntity<?> getAllEmployees() {
        return ResponseEntity.status(200).body(employees);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@Valid @RequestBody Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }
        employees.add(employee);
        return ResponseEntity.status(200).body(new ApiResponse("Employee added successfully"));
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id, @Valid @RequestBody Employee updatedEmp, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equalsIgnoreCase(id)) {
                employees.set(i, updatedEmp);
                return ResponseEntity.status(200).body(new ApiResponse("Employee updated successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee with this ID not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        for (Employee emp : employees) {
            if (emp.getId().equalsIgnoreCase(id)) {
                employees.remove(emp);
                return ResponseEntity.status(200).body(new ApiResponse("Employee deleted successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee with this ID not found"));
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {
        for (Employee emp : employees) {
            if (emp.getId().equalsIgnoreCase(id)) {
                return ResponseEntity.status(200).body(emp);
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee with this ID not found"));
    }

    @PutMapping("/apply-leave/{id}")
    public ResponseEntity<?> applyForLeave(@PathVariable String id) {
        for (Employee emp : employees) {
            if (emp.getId().equalsIgnoreCase(id)) {

                if (emp.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee already on leave"));
                }
                if (emp.getAnnualLeave() <= 0) {
                    return ResponseEntity.status(400).body(new ApiResponse("No annual leave remaining"));
                }

                emp.setOnLeave(true);
                emp.setAnnualLeave(emp.getAnnualLeave() - 1);

                return ResponseEntity.status(200).body(new ApiResponse("Annual leave applied successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee with this ID not found"));
    }

    @PutMapping("/promote/{id}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String id) {
        for (Employee emp : employees) {
            if (emp.getId().equalsIgnoreCase(id)) {

                if (emp.getAge() < 30) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee must be at least 30 years old"));
                }

                if (emp.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee is currently on leave"));
                }

                emp.setPosition("supervisor");
                return ResponseEntity.status(200).body(new ApiResponse("Employee promoted successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee with this ID not found"));
    }

    @GetMapping("/no-leave")
    public ResponseEntity<?> getNoAnnualLeaveEmployees() {
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp.getAnnualLeave() == 0) {
                result.add(emp);
            }
        }
        if (result.isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse("No employees with zero annual leave"));
        }
        return ResponseEntity.status(200).body(result);
    }

    @GetMapping("/search/position/{position}")
    public ResponseEntity<?> searchByPosition(@PathVariable String position) {
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp.getPosition().equalsIgnoreCase(position)) {
                result.add(emp);
            }
        }
        if (result.isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse("No employees found for this position"));
        }
        return ResponseEntity.status(200).body(result);
    }

    @GetMapping("/search/age/{min}/{max}")
    public ResponseEntity<?> getByAgeRange(@PathVariable int min, @PathVariable int max) {
        ArrayList<Employee> result = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp.getAge() >= min && emp.getAge() <= max) {
                result.add(emp);
            }
        }
        if (result.isEmpty()) {
            return ResponseEntity.status(400).body(new ApiResponse("No employees found in this age range"));
        }
        return ResponseEntity.status(200).body(result);
    }
}

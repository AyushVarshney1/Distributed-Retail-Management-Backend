package com.microservices.customer.controller;

import com.microservices.customer.dto.CustomerRequest;
import com.microservices.customer.dto.CustomerResponse;
import com.microservices.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<String> createCustomer(@RequestBody @Valid CustomerRequest customerRequest){
        return ResponseEntity.ok(customerService.createCustomer(customerRequest));
    }

    @PutMapping
    public ResponseEntity<Void> updateCustomer(@RequestBody @Valid CustomerRequest customerRequest){
        customerService.updateCustomer(customerRequest);
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers(){
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{customerID}")
    public ResponseEntity<CustomerResponse> findCustomerById(@PathVariable("customerID") String customerID){
        return ResponseEntity.ok(customerService.findCustomerById(customerID));
    }

    @GetMapping("/exists/{customerID}")
    public ResponseEntity<Boolean> customerExists(@PathVariable("customerID") String customerID){
        return ResponseEntity.ok(customerService.customerExists(customerID));
    }

    @DeleteMapping("/{customerID}")
    public ResponseEntity<Void> deleteCustomerById(@PathVariable("customerID") String customerID){
        customerService.deleteCustomerById(customerID);
        return ResponseEntity.accepted().build();
    }

}

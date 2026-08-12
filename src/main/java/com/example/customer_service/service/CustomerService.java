package com.example.customer_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.customer_service.dto.CustomerLoginRequestDTO;
import com.example.customer_service.dto.CustomerRequestDTO;
import com.example.customer_service.dto.CustomerResponseDTO;
import com.example.customer_service.entity.Customer;
import com.example.customer_service.exception.CustomerNotFoundException;
import com.example.customer_service.exception.EmailAlreadyExistsException;
import com.example.customer_service.exception.InvalidCredentialsException;
import com.example.customer_service.repository.CustomerRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CustomerResponseDTO register(CustomerRequestDTO requestDTO) {
        customerRepository.findByEmail(requestDTO.getEmail()).ifPresent(c -> {
            throw new EmailAlreadyExistsException("Email already exists");
        });

        Customer customer = new Customer();
        customer.setFullName(requestDTO.getFullName());
        customer.setEmail(requestDTO.getEmail());
        customer.setPassword(passwordEncoder.encode(requestDTO.getPassword()));

        Customer saved = customerRepository.save(customer);
        return toResponseDTO(saved);
    }

    public CustomerResponseDTO getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));
        return toResponseDTO(customer);
    }

    public CustomerResponseDTO login(CustomerLoginRequestDTO loginRequestDTO) {
        Customer customer = customerRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("email or password incorrect"));

        if (!passwordEncoder.matches(loginRequestDTO.getPassword(), customer.getPassword())) {
            throw new InvalidCredentialsException("email or password incorrect");
        }

        return toResponseDTO(customer);
    }

    private CustomerResponseDTO toResponseDTO(Customer customer) {
        return new CustomerResponseDTO(customer.getId(), customer.getFullName(), customer.getEmail());
    }
}

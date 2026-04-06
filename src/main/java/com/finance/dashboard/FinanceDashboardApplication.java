package com.finance.dashboard;

import com.finance.dashboard.config.SecurityConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class FinanceDashboardApplication {

     public static void main(String[] args) {

         SpringApplication.run(FinanceDashboardApplication.class, args);
 
    }

}

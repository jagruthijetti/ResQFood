//takes user ID, user name, email, password, phone number and role as parameters and creates a user object


package com.aoop.project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {

    public static final String ROLE_DONOR = "DONOR";
    public static final String ROLE_NGO = "NGO";
    public static final String ROLE_VOLUNTEER = "VOLUNTEER";
    public static final String ROLE_ADMIN = "ADMIN";

    @Id
    private String id;

    private String name;
    private String email;
    private String password;
    private String phone;
    private String role;

    public User() {
    }

    public User(String name, String email, String password,
                String phone, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

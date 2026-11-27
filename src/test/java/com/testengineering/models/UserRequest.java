package com.testengineering.models;

/**
 * POST isteklerinde kullanılmak üzere tasarlanmış POJO (Plain Old Java Object) modeli.
 * Jackson kütüphanesi bu nesneyi otomatik olarak JSON formatına serileştirir.
 */
public class UserRequest {

    private String name;
    private String job;

    public UserRequest() {
    }

    public UserRequest(String name, String job) {
        this.name = name;
        this.job = job;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }
}

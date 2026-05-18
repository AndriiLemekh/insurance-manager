package com.insurance.dao;

import com.insurance.model.Insurance;

import java.util.List;
import java.util.Optional;

public interface InsuranceDao {


    void save(Insurance insurance);

    Optional<Insurance> findById(String id);

    List<Insurance> findAll();

    void update(Insurance insurance);

    void delete(String id);
}

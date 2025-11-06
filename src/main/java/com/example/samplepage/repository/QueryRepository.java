package com.example.samplepage.repository;

import com.example.samplepage.model.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QueryRepository extends JpaRepository<Query, Long> {
    List<Query> findByStudent_Id(Long studentId);
}

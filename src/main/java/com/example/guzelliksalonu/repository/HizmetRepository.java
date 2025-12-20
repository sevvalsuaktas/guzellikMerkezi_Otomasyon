package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Hizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HizmetRepository extends JpaRepository<Hizmet, Long> {
}

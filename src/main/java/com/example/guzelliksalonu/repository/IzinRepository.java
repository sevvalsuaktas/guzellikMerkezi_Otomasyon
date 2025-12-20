package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Izin;
import com.example.guzelliksalonu.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IzinRepository extends JpaRepository<Izin,Long> {
    List<Izin> findByPersonel(Kullanici personel);
}

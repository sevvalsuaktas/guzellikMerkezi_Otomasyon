package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Urun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UrunRepository extends JpaRepository<Urun, Long> {
    @Query("SELECT u FROM Urun u ORDER BY u.urun_id ASC")
    List<Urun> tumUrunleriSiraliGetir();
}

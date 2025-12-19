package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Randevu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

public interface RandevuRepository extends JpaRepository<Randevu, Long> {
    // PostgreSQL'deki prosedürü çağıran metod
    @Procedure(procedureName = "sp_randevu_tamamla")
    void randevuyuTamamla(
            @Param("p_randevu_id") Integer randevuId,
            @Param("p_urun_id") Integer urunId,
            @Param("p_miktar") Integer miktar
    );
}

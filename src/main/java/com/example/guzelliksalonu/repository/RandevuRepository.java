package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.model.Randevu;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RandevuRepository extends JpaRepository<Randevu, Long> {
//    // PostgreSQL'deki prosedürü çağıran metod
//    @Procedure(procedureName = "sp_randevu_tamamla")
//    void randevuyuTamamla(
//            @Param("p_randevu_id") Integer randevu_id,
//            @Param("p_urun_id") Integer urun_id,
//            @Param("p_miktar") Integer stokMiktari
//    );

    @Modifying
    @Transactional
    @Query(value = "CALL sp_randevu_tamamla(:randevu_id)", nativeQuery = true)
    void randevuyuTamamla(@Param("randevu_id") Integer randevu_id);

    @Query("SELECT r FROM Randevu r ORDER BY r.tarih ASC")
    List<Randevu> tumRandevulariSiraliGetir();

    // Müşterinin "TAMAMLANDI" dışındaki (yani aktif olan) en güncel randevusunu getirir
    @Query("SELECT r FROM Randevu r WHERE r.musteri = :musteri AND r.randevu_durum <> :durum ORDER BY r.tarih DESC LIMIT 1")
    Randevu findAktifRandevu(@Param("musteri") Kullanici musteri, @Param("durum") String durum);

    // Personelin "BEKLEMEDE" veya "TAMAMLANDI" durumundaki TÜM randevularını liste olarak getirir
    @Query("SELECT r FROM Randevu r WHERE r.personel = :personel AND r.randevu_durum = :durum")
    List<Randevu> findByPersonelAndDurum(@Param("personel") Kullanici personel, @Param("durum") String durum);

    List<Randevu> findByMusteri(Kullanici musteri);
}


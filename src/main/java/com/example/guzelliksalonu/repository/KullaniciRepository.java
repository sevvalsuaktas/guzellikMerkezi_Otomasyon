package com.example.guzelliksalonu.repository;

import com.example.guzelliksalonu.model.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {
    // Select * from kullanicilar where kullanici_adi = ? sorgusunu otomatik üretir
    Optional<Kullanici> findByKullaniciAdi(String kullanici_adi);

    // Role göre kullanıcıları listelemek için (Örn: Sadece personelleri getir)
    List<Kullanici> findByRol(String rol);
}

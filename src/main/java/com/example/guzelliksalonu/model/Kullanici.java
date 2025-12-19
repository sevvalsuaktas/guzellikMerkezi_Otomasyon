package com.example.guzelliksalonu.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "kullanicilar")
@Data
public class Kullanici {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanici_id") // DB'deki kolon ismi
    private Long id;

    @Column(name = "ad_soyad") // DB'deki kolon ismi
    private String adSoyad; // Java'da kullanacağımız isim (Thymeleaf bunu adSoyad olarak görür)

    @Column(name = "kullanici_adi", unique = true, nullable = false)
    private String kullaniciAdi;

    private String sifre;
    private String rol;
}

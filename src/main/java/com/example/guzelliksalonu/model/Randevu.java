package com.example.guzelliksalonu.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "randevular")
@Data
public class Randevu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long randevu_id;

    @ManyToOne
    @JoinColumn(name = "musteri_id")
    private Kullanici musteri;

    @ManyToOne
    @JoinColumn(name = "personel_id")
    private Kullanici personel;

    @ManyToOne
    @JoinColumn(name = "hizmet_id")
    private Hizmet hizmet;

    private LocalDateTime tarih;
    private String randevu_durum = "BEKLEMEDE"; // Varsayılan değer
}

package com.example.guzelliksalonu.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "izinler")
@Data
public class Izin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long izin_id;

    @ManyToOne
    @JoinColumn(name = "personel_id")
    private Kullanici personel;

    private LocalDate izin_tarih;
    private String aciklama;
}

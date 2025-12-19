package com.example.guzelliksalonu.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "urunler")
@Data
public class Urun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long urun_id;

    private String urun_adi;
    private Integer stokMiktari;
    private Integer kritikSeviye;
}

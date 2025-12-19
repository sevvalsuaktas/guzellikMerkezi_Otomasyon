package com.example.guzelliksalonu.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hizmetler")
@Data
public class Hizmet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hizmet_id;
    private String hizmet_adi;
    private Double hizmet_fiyati;
    private Integer hizmet_sure;
}

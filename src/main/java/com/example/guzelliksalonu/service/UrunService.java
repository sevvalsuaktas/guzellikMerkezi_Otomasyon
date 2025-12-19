package com.example.guzelliksalonu.service;

import com.example.guzelliksalonu.model.Urun;
import com.example.guzelliksalonu.repository.UrunRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UrunService {
    @Autowired
    private UrunRepository urunRepository;

    public List<Urun> tumUrunleriGetir() {
        return urunRepository.findAll();
    }
}

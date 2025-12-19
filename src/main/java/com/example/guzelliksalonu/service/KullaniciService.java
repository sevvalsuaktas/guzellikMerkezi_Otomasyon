package com.example.guzelliksalonu.service;

import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.repository.KullaniciRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class KullaniciService {
    @Autowired
    private KullaniciRepository kullaniciRepository;

    // Yeni kullanıcı kaydetme (Kayıt ol ekranı için)
    public Kullanici kaydet(Kullanici kullanici){
        return kullaniciRepository.save(kullanici);
    }

    // Giriş kontrolü
    public Kullanici girisYap(String kullaniciAdi, String sifre){
        Optional<Kullanici> kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi);
        if(kullanici.isPresent() && kullanici.get().getSifre().equals(sifre)){
            return kullanici.get();
        }
        return null; // Şifre yanlışsa veya kullanıcı yoksa
    }
}

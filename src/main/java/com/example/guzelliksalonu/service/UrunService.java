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
        //return urunRepository.findAll();
        return urunRepository.tumUrunleriSiraliGetir();
    }

    public void stokDus(Long urun_id, Integer stokMiktari) {
        Urun urun = urunRepository.findById(urun_id)
                .orElseThrow(() -> new RuntimeException("Ürün bulunamadı"));
        urun.setStokMiktari(urun.getStokMiktari() - stokMiktari);
        urunRepository.save(urun); // burada trigger devreye girecek
    }

    public Urun urunBul(Long id) {
        // ID null gelirse null döndür, hata verme
        if (id == null) return null;

        // Veritabanından ürünü bul, yoksa null dön
        return urunRepository.findById(id).orElse(null);
    }
}

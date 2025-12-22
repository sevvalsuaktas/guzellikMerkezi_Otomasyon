package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.model.Hizmet;
import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.model.Randevu;
import com.example.guzelliksalonu.model.Urun;
import com.example.guzelliksalonu.repository.HizmetRepository;
import com.example.guzelliksalonu.repository.KullaniciRepository;
import com.example.guzelliksalonu.repository.RandevuRepository;
import com.example.guzelliksalonu.repository.UrunRepository;
import com.example.guzelliksalonu.service.UrunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/dashboard/mudur")
public class MudurController {
    @Autowired
    private UrunService urunService;
    @Autowired
    private RandevuRepository randevuRepository;
    @Autowired
    private UrunRepository urunRepository;
    @Autowired
    private HizmetRepository  hizmetRepository;
    @Autowired
    private KullaniciRepository kullaniciRepository;

    @GetMapping
    public String mudurAnaSayfa(Model model) {

        model.addAttribute("urunler", urunService.tumUrunleriGetir());
        model.addAttribute("randevular", randevuRepository.findAll());
        model.addAttribute("hizmetler", hizmetRepository.findAll());
        model.addAttribute("personeller", kullaniciRepository.findByRol("PERSONEL"));
        model.addAttribute("musteriler", kullaniciRepository.findByRol("MUSTERİ"));
        model.addAttribute("tumKullanicilar", kullaniciRepository.findAll());

        return "dashboard/mudur";
    }

    @PostMapping("/stok-dus")
    public String stokDus(@RequestParam Long urun_id, @RequestParam Integer stokMiktari, RedirectAttributes redirectAttributes) {
        try {
            urunService.stokDus(urun_id, stokMiktari);
            redirectAttributes.addFlashAttribute("mesaj", "Stok başarıyla güncellendi.");
        } catch (Exception e) {
            // Burada Trigger'dan gelen "Hata: Stok yetersiz!" mesajını yakalıyoruz
            redirectAttributes.addFlashAttribute("hata", "İşlem iptal: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/randevu-tamamla")
    public String randevuTamamla(@RequestParam Long randevu_id, RedirectAttributes redirectAttributes) {
        try {
            randevuRepository.randevuyuTamamla(randevu_id.intValue());
            redirectAttributes.addFlashAttribute("mesaj", "Randevu başarıyla tamamlandı.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "İşlem başarısız: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/randevu-sil")
    public String randevuSil(@RequestParam Long randevu_id, RedirectAttributes redirectAttributes) {
        try {
            randevuRepository.deleteById(randevu_id);
            redirectAttributes.addFlashAttribute("mesaj", "Randevu başarıyla silindi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Silme işlemi başarısız: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/randevu-ekle")
    public String randevuEkle(
            @RequestParam Long hizmet_id,
            @RequestParam Long personel_id,
            @RequestParam Long musteri_id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime tarih,
            RedirectAttributes redirectAttributes) {

        try {
            Randevu randevu = new Randevu();

            Hizmet h = hizmetRepository.findById(hizmet_id).orElse(null);
            Kullanici p = kullaniciRepository.findById(personel_id).orElse(null);
            Kullanici m = kullaniciRepository.findById(musteri_id).orElse(null);

            if(h == null || p == null || m == null) {
                throw new RuntimeException("Seçilen hizmet, personel veya müşteri bulunamadı!");
            }

            randevu.setHizmet(h);
            randevu.setPersonel(p);
            randevu.setMusteri(m);
            randevu.setTarih(tarih);
            randevu.setRandevu_durum("BEKLEMEDE");

            randevuRepository.save(randevu);
            redirectAttributes.addFlashAttribute("mesaj", "Randevu başarıyla oluşturuldu.");

        } catch (Exception e) {
            String hataMesaji = e.getMessage();
            if(hataMesaji != null && hataMesaji.contains("09:00 - 18:00")) {
                redirectAttributes.addFlashAttribute("hata", "Randevu saatleri 09:00 - 18:00 arasında olmalıdır!");
            } else if (hataMesaji != null && hataMesaji.contains("izinlidir")) {
                redirectAttributes.addFlashAttribute("hata", "Personel o tarihte izinli!");
            } else if (hataMesaji != null && hataMesaji.contains("başka bir randevusu")) {
                redirectAttributes.addFlashAttribute("hata", "Personel o saatte dolu!");
            } else {
                redirectAttributes.addFlashAttribute("hata", "Randevu oluşturulamadı. Lütfen bilgileri kontrol edin.");
            }
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/urun/ekle")
    public String urunEkle(@ModelAttribute Urun urun, RedirectAttributes redirectAttributes) {
        try {
            urunRepository.save(urun);
            redirectAttributes.addFlashAttribute("mesaj", "Yeni ürün başarıyla eklendi!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Ürün eklenemedi: Veri formatı hatalı.");
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/urun/stok-artir")
    public String stokArtir(@RequestParam Long urun_id, @RequestParam Integer stokMiktari, RedirectAttributes redirectAttributes) {
        Urun urun = urunRepository.findById(urun_id).orElse(null);
        if (urun != null) {
            urun.setStokMiktari(urun.getStokMiktari() + stokMiktari);
            urunRepository.save(urun);
            redirectAttributes.addFlashAttribute("mesaj", urun.getUrun_adi() + " stoğu güncellendi!");
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/urun/sil")
    public String urunSil(@RequestParam Long urun_id, RedirectAttributes redirectAttributes) {
        try {
            urunRepository.deleteById(urun_id);
            redirectAttributes.addFlashAttribute("mesaj", "Ürün başarıyla silindi.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("hata", "Bu ürün silinemez! Çünkü şu an bir HİZMETE bağlı. Önce hizmet ayarlarından bağlantıyı kaldırın.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Ürün silinemedi: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/kullanici/ekle")
    public String kullaniciEkle(@ModelAttribute Kullanici kullanici, RedirectAttributes redirectAttributes) {
        try {
            if (kullanici.getSifre() == null || kullanici.getSifre().isEmpty()) {
                kullanici.setSifre("12345678");
            }
            kullaniciRepository.save(kullanici);
            redirectAttributes.addFlashAttribute("mesaj", "Kullanıcı başarıyla oluşturuldu: " + kullanici.getAdSoyad());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Kullanıcı eklenemedi.");
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/kullanici/guncelle")
    public String kullaniciGuncelle(@ModelAttribute Kullanici kullanici, RedirectAttributes redirectAttributes) {
        try {
            Kullanici mevcut = kullaniciRepository.findById(kullanici.getId()).orElse(null);
            if (mevcut != null) {
                mevcut.setAdSoyad(kullanici.getAdSoyad());
                mevcut.setKullaniciAdi(kullanici.getKullaniciAdi());
                mevcut.setRol(kullanici.getRol());
                // Eğer şifre alanına yeni bir şey yazıldıysa güncelle, yoksa eski şifre kalsın
                if (kullanici.getSifre() != null && !kullanici.getSifre().isEmpty()) {
                    mevcut.setSifre(kullanici.getSifre());
                }
                kullaniciRepository.save(mevcut);
                redirectAttributes.addFlashAttribute("mesaj", "Kullanıcı bilgileri güncellendi.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Güncelleme hatası: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/kullanici/sil")
    public String kullaniciSil(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            kullaniciRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mesaj", "Kullanıcı silindi.");
        } catch (Exception e) {
            // Eğer kullanıcının randevusu varsa veritabanı silmeye izin vermez (Constraint hatası)
            redirectAttributes.addFlashAttribute("hata", "Bu kullanıcı silinemez çünkü ait olduğu randevular var!");
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/hizmet/guncelle")
    public String hizmetGuncelle(
            @RequestParam Long hizmet_id,
            @RequestParam String ad,
            @RequestParam Double hizmet_fiyati,
            @RequestParam Integer hizmet_sure,
            @RequestParam(required = false) Long urun_id,
            RedirectAttributes redirectAttributes) {

        try {
            Hizmet hizmet = hizmetRepository.findById(hizmet_id).orElse(null);
            if (hizmet != null) {
                hizmet.setAd(ad);
                hizmet.setHizmet_fiyati(hizmet_fiyati);
                hizmet.setHizmet_sure(hizmet_sure);

                // Eğer ürün seçildiyse bağla, seçilmediyse (Yok) yap
                if (urun_id != null) {
                    Urun urun = urunRepository.findById(urun_id).orElse(null);
                    hizmet.setUrun_id(urun != null ? urun.getUrun_id().intValue() : null);
                } else {
                    hizmet.setUrun_id(null);
                }

                hizmetRepository.save(hizmet);
                redirectAttributes.addFlashAttribute("mesaj", "Hizmet ve ürün bağlantısı güncellendi.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Güncelleme hatası: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }

    @PostMapping("/hizmet/ekle")
    public String hizmetEkle(
            @RequestParam String ad,
            @RequestParam Double hizmet_fiyati,
            @RequestParam Integer hizmet_sure,
            @RequestParam(required = false) Long urun_id,
            RedirectAttributes redirectAttributes) {

        try {
            Hizmet yeniHizmet = new Hizmet();
            yeniHizmet.setAd(ad);
            yeniHizmet.setHizmet_fiyati(hizmet_fiyati);
            yeniHizmet.setHizmet_sure(hizmet_sure);

            if (urun_id != null) {
                Urun urun = urunRepository.findById(urun_id).orElse(null);
                yeniHizmet.setUrun_id(urun != null ? urun.getUrun_id().intValue() : null);
            } else {
                yeniHizmet.setUrun_id(null);
            }

            hizmetRepository.save(yeniHizmet);
            redirectAttributes.addFlashAttribute("mesaj", "Yeni hizmet başarıyla eklendi!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Hizmet eklenemedi: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }
}

package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.model.Randevu;
import com.example.guzelliksalonu.repository.HizmetRepository;
import com.example.guzelliksalonu.repository.KullaniciRepository;
import com.example.guzelliksalonu.repository.RandevuRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/dashboard/musteri")
public class MusteriController {

    @Autowired
    private HizmetRepository hizmetRepository;

    @Autowired
    private KullaniciRepository kullaniciRepository;

    @Autowired
    private RandevuRepository randevuRepository;

    @GetMapping
    public String musteriPaneli(Model model, HttpSession session) {
        Kullanici musteri = (Kullanici) session.getAttribute("oturumdakiKullanici");
        if (musteri == null) return "redirect:/login";

        // Eğer "Yeni Randevu Al" butonuna basılmamışsa (yeni == false) aktif randevu kontrolü yap
//        if (!yeni) {
//            Randevu aktifRandevu = randevuRepository.findAktifRandevu(musteri, "TAMAMLANDI");
//            if (aktifRandevu != null) {
//                model.addAttribute("randevu", aktifRandevu);
//                return "dashboard/randevu_detay";
//            }
//        }

        // "yeni=true" ise veya aktif randevu yoksa formu göster
        model.addAttribute("hizmetler", hizmetRepository.findAll());
        model.addAttribute("personeller", kullaniciRepository.findByRol("PERSONEL"));
        model.addAttribute("randevularim", randevuRepository.findByMusteri(musteri));
        return "dashboard/musteri";
    }

    @PostMapping("/randevu-al")
    public String randevuAl(@RequestParam Long hizmet_id,
                            @RequestParam Long personel_id,
                            @RequestParam String tarih,
                            HttpSession session,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        try {
            Kullanici musteri = (Kullanici) session.getAttribute("oturumdakiKullanici");

            Randevu yeni = new Randevu();
            yeni.setMusteri(musteri);
            yeni.setPersonel(kullaniciRepository.findById(personel_id).orElse(null));
            yeni.setHizmet(hizmetRepository.findById(hizmet_id).orElse(null));
            yeni.setTarih(LocalDateTime.parse(tarih));
            yeni.setRandevu_durum("BEKLEMEDE");

            // 3. Veritabanına kaydediyoruz trigger burda devreye girecek
            Randevu kaydedilenRandevu = randevuRepository.save(yeni);

            model.addAttribute("randevu", kaydedilenRandevu);
            return "dashboard/randevu_detay";
        } catch (Exception e) {
            String hataMesaji = e.getMessage();

            if (hataMesaji.contains("izinlidir")) {
                redirectAttributes.addFlashAttribute("hata", "⚠️ Seçilen personel bu tarihte izinlidir, lütfen başka tarih seçin.");
            } else if (hataMesaji.contains("başka bir randevusu var")) {
                redirectAttributes.addFlashAttribute("hata", "⚠️ Personelin bu saatte dolu! Lütfen başka bir saat seçin.");
            } else if (hataMesaji.contains("09:00 - 18:00")) {
                redirectAttributes.addFlashAttribute("hata", "⚠️ Randevular sadece 09:00 - 18:00 çalışma saatleri arasında alınabilir!");
            } else {
                redirectAttributes.addFlashAttribute("hata", "Bir hata oluştu, lütfen bilgileri kontrol edip tekrar deneyin.");
            }
            return "redirect:/dashboard/musteri";
        }
    }

    // Randevu İptal Metodu
    @PostMapping("/randevu-iptal")
    public String randevuIptal(@RequestParam Long randevuId, RedirectAttributes redirectAttributes) {
        try {
            Randevu randevu = randevuRepository.findById(randevuId).orElse(null);
            if (randevu != null) {
                // Randevuyu tamamen silmek yerine durumunu İPTAL olarak güncelleyelim
                randevu.setRandevu_durum("İPTAL EDİLDİ");
                randevuRepository.save(randevu);
                redirectAttributes.addFlashAttribute("mesaj", "Randevunuz iptal edildi.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "İptal işlemi başarısız: " + e.getMessage());
        }
        return "redirect:/dashboard/musteri";
    }
}

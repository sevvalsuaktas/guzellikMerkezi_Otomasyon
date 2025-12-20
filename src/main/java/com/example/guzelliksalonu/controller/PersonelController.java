package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.model.Izin;
import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.model.Urun;
import com.example.guzelliksalonu.repository.IzinRepository;
import com.example.guzelliksalonu.repository.RandevuRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/dashboard/personel")
public class PersonelController {

    @Autowired
    private RandevuRepository randevuRepository;

    @Autowired
    private IzinRepository izinRepository;

    @GetMapping
    public String personelPaneli(Model model, HttpSession session) {
        Kullanici personel = (Kullanici) session.getAttribute("oturumdakiKullanici");
        if (personel == null) {
            return "redirect:/login";
        }

        model.addAttribute("aktifRandevular", randevuRepository.findByPersonelAndDurum(personel, "BEKLEMEDE"));
        model.addAttribute("gecmisRandevular", randevuRepository.findByPersonelAndDurum(personel, "TAMAMLANDI"));

        // Personelin izin günleri
        model.addAttribute("izinler", izinRepository.findByPersonel(personel));
        return "dashboard/personel";
    }

    @PostMapping("izin/ekle")
    public String izinEkle(@RequestParam String tarih, HttpSession session, RedirectAttributes redirectAttributes) {
        Kullanici personel = (Kullanici)  session.getAttribute("oturumdakiKullanici");
        try {
            Izin yeniIzin = new Izin();
            yeniIzin.setPersonel(personel);
            yeniIzin.setTarih(LocalDate.parse(tarih));

            izinRepository.save(yeniIzin);
            redirectAttributes.addFlashAttribute("mesaj", "İzin gününüz başarıyla kaydedildi!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "İzin kaydedilemedi: " + e.getMessage());
        }
        return "redirect:/dashboard/personel";
    }

    @PostMapping("izin/sil")
    public String izinSil(@RequestParam Long izin_id, RedirectAttributes redirectAttributes) {
        try {
            izinRepository.deleteById(izin_id);
            redirectAttributes.addFlashAttribute("mesaj", "İzin kaydınız başarıyla silindi!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "İzin kaydı silinemedi: " + e.getMessage());
        }
        return "redirect:/dashboard/personel";
    }
}

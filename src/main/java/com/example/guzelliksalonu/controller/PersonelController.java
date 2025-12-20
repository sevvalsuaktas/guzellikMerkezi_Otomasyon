package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.repository.IzinRepository;
import com.example.guzelliksalonu.repository.RandevuRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
}

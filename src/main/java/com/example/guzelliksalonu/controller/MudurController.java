package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.repository.RandevuRepository;
import com.example.guzelliksalonu.service.UrunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard/mudur")
public class MudurController {
    @Autowired
    private UrunService urunService;

    @Autowired
    private RandevuRepository randevuRepository;

    @GetMapping
    public String mudurAnaSayfa(Model model) {
        // Veritabanından tüm ürünleri çek ve sayfaya gönder
        model.addAttribute("urunler", urunService.tumUrunleriGetir());

        // Veritabanından tüm randevuları çek ve sayfaya gönder
        model.addAttribute("randevular", randevuRepository.findAll());

        return "dashboard/mudur"; // templates/dashboard/mudur.html dosyasını açar
    }
}

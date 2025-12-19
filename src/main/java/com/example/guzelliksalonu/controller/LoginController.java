package com.example.guzelliksalonu.controller;

import org.springframework.ui.Model;
import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.service.KullaniciService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    @Autowired
    private KullaniciService kullaniciService;

    @GetMapping("/login")
    public String loginSayfasi(){
        return "login"; // templates/login.html'i arayacak
    }

    @PostMapping("/login")
    public String girisYap(@RequestParam String kullaniciAdi,
                           @RequestParam String sifre,
                           HttpSession session,
                           Model model){
        Kullanici kullanici = kullaniciService.girisYap(kullaniciAdi, sifre);

        if(kullanici != null){
            session.setAttribute("oturumdakiKullanici", kullanici);

            if(kullanici.getRol().equals("MUDUR")) {
                return "redirect:/dashboard/mudur";
            } else if (kullanici.getRol().equals("PERSONEL")) {
                return "redirect:/dashboard/personel";
            } else {
                return "redirect:/dashboard/musteri";
            }
        }

        model.addAttribute("hata", "Geçersiz kullanıcı adı veya şifre!");
        return "login";
    }
}

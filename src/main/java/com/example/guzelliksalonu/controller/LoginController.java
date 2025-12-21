package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.repository.KullaniciRepository;
import org.springframework.ui.Model;
import com.example.guzelliksalonu.model.Kullanici;
import com.example.guzelliksalonu.service.KullaniciService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
    @Autowired
    private KullaniciService kullaniciService;
    @Autowired
    private KullaniciRepository kullaniciRepository;

    @GetMapping("/")
    public String kokDizin() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String anaSayfa(HttpSession session) {
        Kullanici kullanici = (Kullanici) session.getAttribute("oturumdakiKullanici");
        if (kullanici != null) {
            if ("MUDUR".equals(kullanici.getRol())) {
                return "redirect:/dashboard/mudur";
            } else if ("PERSONEL".equals(kullanici.getRol())) {
                return "redirect:/dashboard/personel";
            } else {
                return "redirect:/dashboard/musteri";
            }
        }
        return "login";
    }

    @GetMapping("/logout")
    public String cikisYap(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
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
            } else if (kullanici.getRol().equals("MUSTERİ")) {
                return "redirect:/dashboard/musteri";
            } else {
                return "redirect:/dashboard/personel";
            }
        }

        model.addAttribute("hata", "Geçersiz kullanıcı adı veya şifre!");
        return "login";
    }

    @GetMapping("/register")
    public String registerSayfasi(){
        return "register";
    }

    @PostMapping("/register")
    public String kayitOl(@RequestParam String adSoyad,
                          @RequestParam String kullaniciAdi,
                          @RequestParam String sifre,
                          RedirectAttributes redirectAttributes) {

        Kullanici yeniKullanici = new Kullanici();
        yeniKullanici.setAdSoyad(adSoyad);
        yeniKullanici.setKullaniciAdi(kullaniciAdi);
        yeniKullanici.setSifre(sifre);
        yeniKullanici.setRol("MUSTERİ");
        if (yeniKullanici.getSifre() == null || yeniKullanici.getSifre().length() < 8) {
            redirectAttributes.addFlashAttribute("hata", "Şifre en az 8 karakter uzunluğunda olmalıdır!");
            return "redirect:/register";
        }
        kullaniciRepository.save(yeniKullanici);

        return "redirect:/login?kayitBasarili";
    }
}

package com.example.guzelliksalonu.controller;

import com.example.guzelliksalonu.model.Randevu;
import com.example.guzelliksalonu.repository.RandevuRepository;
import com.example.guzelliksalonu.service.UrunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
            // 1. Randevuyu bul
            Randevu randevu = randevuRepository.findById(randevu_id).orElse(null);

            if (randevu != null && randevu.getHizmet() != null) {
                // 2. Hizmetin hangi ürünü kullandığını al
                Integer bagliUrunId = randevu.getHizmet().getUrun_id();

                // 3. Stored Procedure'ü çağır (Otomatik stok düşürür)
                // p_miktar her işlemde 1 adet düşecek şekilde ayarlandı
                randevuRepository.randevuyuTamamla(randevu_id.intValue(), bagliUrunId, 1);

                redirectAttributes.addFlashAttribute("mesaj", "Randevu tamamlandı ve stok güncellendi!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Hata: " + e.getMessage());
        }
        return "redirect:/dashboard/mudur";
    }
}

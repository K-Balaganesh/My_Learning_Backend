package com.example.samplepage.SampleController;

import com.example.samplepage.model.Ebook;
import com.example.samplepage.service.EbookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/ebooks")
public class EbookController {
    @Autowired
    private EbookService ebookService;

    @PostMapping
    public Ebook uploadEbook(@RequestBody Ebook ebook) {
        return ebookService.save(ebook);
    }

    @GetMapping
    public List<Ebook> getAllEbooks() {
        return ebookService.findAll();
    }
}
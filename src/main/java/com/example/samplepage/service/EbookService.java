package com.example.samplepage.service;

import com.example.samplepage.model.Ebook;
import com.example.samplepage.repository.EbookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EbookService {
    @Autowired
    private EbookRepository repo;

    public Ebook save(Ebook ebook) {
        return repo.save(ebook);
    }

    public List<Ebook> findAll() {
        return repo.findAll();
    }
}

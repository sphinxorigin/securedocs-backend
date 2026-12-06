package de.htw.securedocs;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {
    private final DocumentRepository repository;

    public DocumentService(DocumentRepository repository) {
        this.repository = repository;
    }

    public List<Document> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    public Document create(DocumentRequest request) {
        String description = request.description() == null ? "" : request.description().trim();
        return repository.save(new Document(request.filename().trim(), description));
    }
}

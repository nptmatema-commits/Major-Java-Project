package com.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Optional<Resource> getResourceById(Long id) {
        return resourceRepository.findById(id);
    }

    public Resource createResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    public Resource updateResource(Long id, Resource updated) {
        return resourceRepository.findById(id).map(r -> {
            r.setName(updated.getName());
            r.setType(updated.getType());
            r.setStatus(updated.getStatus());
            r.setDescription(updated.getDescription());
            return resourceRepository.save(r);
        }).orElseThrow(() -> new RuntimeException("Resource not found: " + id));
    }

    public void deleteResource(Long id) {
        resourceRepository.deleteById(id);
    }
}

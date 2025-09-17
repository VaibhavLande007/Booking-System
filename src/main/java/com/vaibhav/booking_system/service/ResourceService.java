package com.vaibhav.booking_system.service;


import com.vaibhav.booking_system.dto.ResourceDto;
import com.vaibhav.booking_system.entity.Resource;
import com.vaibhav.booking_system.exception.ResourceNotFoundException;
import com.vaibhav.booking_system.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public Page<ResourceDto> getAllResources(Pageable pageable) {
        return resourceRepository.findByActiveTrue(pageable)
                .map(this::toDto);
    }

    public ResourceDto getResourceById(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        return toDto(resource);
    }

    public ResourceDto createResource(ResourceDto dto) {
        Resource resource = toEntity(dto);
        Resource saved = resourceRepository.save(resource);
        return toDto(saved);
    }

    public ResourceDto updateResource(Long id, ResourceDto dto) {
        Resource existing = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));

        existing.setName(dto.getName());
        existing.setType(dto.getType());
        existing.setDescription(dto.getDescription());
        existing.setCapacity(dto.getCapacity());
        existing.setActive(dto.getActive());

        Resource updated = resourceRepository.save(existing);
        return toDto(updated);
    }

    public void deleteResource(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        resource.setActive(false); // Soft delete
        resourceRepository.save(resource);
    }

    private ResourceDto toDto(Resource resource) {
        ResourceDto dto = new ResourceDto();
        dto.setId(resource.getId());
        dto.setName(resource.getName());
        dto.setType(resource.getType());
        dto.setDescription(resource.getDescription());
        dto.setCapacity(resource.getCapacity());
        dto.setActive(resource.getActive());
        return dto;
    }

    private Resource toEntity(ResourceDto dto) {
        Resource resource = new Resource();
        resource.setName(dto.getName());
        resource.setType(dto.getType());
        resource.setDescription(dto.getDescription());
        resource.setCapacity(dto.getCapacity());
        resource.setActive(dto.getActive() != null ? dto.getActive() : true);
        return resource;
    }
}
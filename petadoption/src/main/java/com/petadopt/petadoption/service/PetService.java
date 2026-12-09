package com.petadopt.petadoption.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.petadopt.petadoption.dto.PetRequest;
import com.petadopt.petadoption.entity.Pet;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.PetRepository;

@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    // Saare pets
    public List<Pet> getAllPets() {
        return petRepository.findAll(Sort.by("id"));
    }

    // Ek pet
    public Pet getPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id " + id));
    }

    // Naya pet (ID khud agli ban jati hai)
    public Pet createPet(PetRequest request) {

        Long nextId = petRepository.findTopByOrderByIdDesc()
                .map(pet -> pet.getId() + 1)
                .orElse(100001L);

        Pet pet = new Pet();
        pet.setId(nextId);
        applyRequest(pet, request);

        return petRepository.save(pet);
    }

    // Pet edit
    public Pet updatePet(Long id, PetRequest request) {

        Pet pet = getPetById(id);
        applyRequest(pet, request);

        return petRepository.save(pet);
    }

    // Pet delete
    public void deletePet(Long id) {

        Pet pet = getPetById(id);
        petRepository.delete(pet);
    }

    // Form ka data pet me bharna
    private void applyRequest(Pet pet, PetRequest request) {
        pet.setName(request.getName());
        pet.setType(request.getType());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setGender(request.getGender());
        pet.setImage(request.getImage());
        pet.setDescription(request.getDescription());
        pet.setLocation(request.getLocation());
        pet.setFee(request.getFee());
        pet.setStock(request.getStock());
        pet.setStatus(request.getStatus());
        pet.setVaccinated(request.getVaccinated());
    }
}
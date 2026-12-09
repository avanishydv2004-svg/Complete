package com.petadopt.petadoption.service;

import org.springframework.stereotype.Service;

import com.petadopt.petadoption.dto.DashboardStatsResponse;
import com.petadopt.petadoption.repository.AdoptionRequestRepository;
import com.petadopt.petadoption.repository.PetRepository;
import com.petadopt.petadoption.repository.ProductRepository;
import com.petadopt.petadoption.repository.ProductRequestRepository;
import com.petadopt.petadoption.repository.SurrenderRequestRepository;
import com.petadopt.petadoption.repository.VaccinationRequestRepository;

@Service
public class DashboardService {

    private final PetRepository petRepository;
    private final ProductRepository productRepository;
    private final AdoptionRequestRepository adoptionRepository;
    private final ProductRequestRepository productRequestRepository;
    private final SurrenderRequestRepository surrenderRepository;
    private final VaccinationRequestRepository vaccinationRepository;

    public DashboardService(PetRepository petRepository,
                            ProductRepository productRepository,
                            AdoptionRequestRepository adoptionRepository,
                            ProductRequestRepository productRequestRepository,
                            SurrenderRequestRepository surrenderRepository,
                            VaccinationRequestRepository vaccinationRepository) {
        this.petRepository = petRepository;
        this.productRepository = productRepository;
        this.adoptionRepository = adoptionRepository;
        this.productRequestRepository = productRequestRepository;
        this.surrenderRepository = surrenderRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    public DashboardStatsResponse getStats() {

        long adoptions = adoptionRepository.count();
        long productOrders = productRequestRepository.count();
        long surrenders = surrenderRepository.count();
        long vaccinations = vaccinationRepository.count();

        return new DashboardStatsResponse(
                petRepository.count(),
                adoptions,
                pendingCount(adoptions,
                        adoptionRepository.countByStatusNot("Adopted"),
                        adoptionRepository.countByStatusNot("Cancelled")),
                productRepository.count(),
                productOrders,
                pendingCount(productOrders,
                        productRequestRepository.countByStatusNot("Delivered"),
                        productRequestRepository.countByStatusNot("Cancelled")),
                surrenders,
                pendingCount(surrenders,
                        surrenderRepository.countByStatusNot("Reviewed"),
                        surrenderRepository.countByStatusNot("Cancelled")),
                vaccinations,
                pendingCount(vaccinations,
                        vaccinationRepository.countByStatusNot("Completed"),
                        vaccinationRepository.countByStatusNot("Cancelled")));
    }

    // Pending = jo na kaam hua (done) aur na cancel hua
    // total: saari requests, notDone: jinka status "done" nahi, notCancelled: jinka status "Cancelled" nahi
    private long pendingCount(long total, long notDone, long notCancelled) {
        long cancelled = total - notCancelled;
        return notDone - cancelled;
    }
}
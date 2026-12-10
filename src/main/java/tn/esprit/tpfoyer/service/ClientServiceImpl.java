package tn.esprit.tpfoyer.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.exception.ResourceNotFoundException;
import tn.esprit.tpfoyer.repository.IClientRepository;
import tn.esprit.tpfoyer.web.dto.TopClientDTO;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;

    // CREATE
    @Override
    public Client create(Client client) {

        if (client.getIdClient() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau client ne doit pas avoir d'identifiant"
            );
        }

        verifierClient(client);

        return clientRepository.save(client);
    }

    // READ ONE
    @Override
    public Client findById(Long id) {

        return clientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client", id
                        )
                );
    }

    // READ ALL
    @Override
    public List<Client> findAll() {

        return clientRepository.findAll();
    }

    // UPDATE
    @Override
    public Client update(Long id, Client client) {

        Client existant = findById(id);

        verifierClient(client);

        existant.setNom(client.getNom());
        existant.setPrenom(client.getPrenom());
        existant.setEmail(client.getEmail());
        existant.setTelephone(client.getTelephone());
        existant.setNumPermis(client.getNumPermis());
        existant.setDateInscription(client.getDateInscription());

        return clientRepository.save(existant);
    }

    // DELETE
    @Override
    public void deleteById(Long id) {

        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Client", id
            );
        }

        clientRepository.deleteById(id);
    }

    // ATELIER 9 - JPQL 4
    // Top 5 des clients ayant effectué
    // le plus de réservations

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> getTop5Clients() {

        Pageable pageable = PageRequest.of(0, 5);

        return clientRepository.findTopClients(pageable);
    }

    // VALIDATION
    private void verifierClient(Client client) {

        if (client.getNom() == null ||
                client.getNom().isBlank()) {

            throw new IllegalArgumentException(
                    "Le nom du client est obligatoire"
            );
        }

        if (client.getPrenom() == null ||
                client.getPrenom().isBlank()) {

            throw new IllegalArgumentException(
                    "Le prénom du client est obligatoire"
            );
        }

        if (client.getEmail() == null ||
                client.getEmail().isBlank()) {

            throw new IllegalArgumentException(
                    "L'email du client est obligatoire"
            );
        }
    }
}
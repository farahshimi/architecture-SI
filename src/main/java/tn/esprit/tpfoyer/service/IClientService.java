package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.web.dto.TopClientDTO;

import java.util.List;

public interface IClientService {

    Client create(Client client);

    Client findById(Long id);

    List<Client> findAll();

    Client update(Long id, Client client);

    void deleteById(Long id);

    // ATELIER 9 - JPQL 4
    List<TopClientDTO> getTop5Clients();
}
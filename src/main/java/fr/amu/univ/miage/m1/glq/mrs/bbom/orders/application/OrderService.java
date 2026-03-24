package fr.amu.univ.miage.m1.glq.mrs.bbom.orders.application;

import fr.amu.univ.miage.m1.glq.mrs.bbom.orders.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    /**
     * Récupère toutes les commandes triées par ID décroissant.
     */
    List<Order> findAllByOrderByIdDesc();

    /**
     * Récupère une commande par son ID.
     */
    Optional<Order> findById(Long id);

    /**
     * Crée une nouvelle commande vide.
     */
    Order create();

    /**
     * Sauvegarde une commande (création ou mise à jour).
     */
    Order save(Order order);

    /**
     * Valide une commande.
     */
    Order validate(Long id);
}



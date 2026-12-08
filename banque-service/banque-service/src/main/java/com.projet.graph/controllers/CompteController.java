package com.projet.graph.controllers;

import com.projet.graph.entities.Compte;
import com.projet.graph.entities.Transaction;
import com.projet.graph.entities.TransactionRequest;
import com.projet.graph.entities.TypeCompte;
import com.projet.graph.entities.TypeTransaction;
import com.projet.graph.repositories.CompteRepository;
import com.projet.graph.repositories.TransactionRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class CompteController {

    public record CompteRequest(double solde, String dateCreation, TypeCompte type) { }
    public record SoldeStats(int count, double sum, double average) { }

    private final CompteRepository repo;
    private final TransactionRepository transactionRepository;

    public CompteController(CompteRepository repo, TransactionRepository transactionRepository) {
        this.repo = repo;
        this.transactionRepository = transactionRepository;
    }

    // ===== Comptes =====

    @QueryMapping
    public List<Compte> allComptes() {
        return repo.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        return repo.findById(id).orElse(null);
    }

    @QueryMapping
    public SoldeStats totalSolde() {
        List<Compte> comptes = repo.findAll();
        double sum = comptes.stream().mapToDouble(Compte::getSolde).sum();
        int count = comptes.size();
        return new SoldeStats(count, sum, count == 0 ? 0 : sum / count);
    }

    @MutationMapping
    public Compte saveCompte(@Argument CompteRequest compte) {
        return repo.save(new Compte(null, compte.solde(), compte.dateCreation(), compte.type()));
    }

    @MutationMapping
    public Compte addCompte(@Argument Double solde, @Argument TypeCompte type) {
        String date = LocalDate.now().toString();
        return repo.save(new Compte(null, solde, date, type));
    }

    // ===== Transactions =====

    @MutationMapping
    public Transaction addTransaction(@Argument TransactionRequest transaction) {
        Compte compte = repo.findById(transaction.getCompteId())
                .orElseThrow(() -> new RuntimeException("Compte not found"));

        Transaction t = new Transaction();
        t.setMontant(transaction.getMontant());
        t.setDate(transaction.getDate());
        t.setType(transaction.getType());
        t.setCompte(compte);
        return transactionRepository.save(t);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        return transactionRepository.findByCompte(compte);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of(
                "count", count,
                "sumDepots", sumDepots,
                "sumRetraits", sumRetraits
        );
    }
    @SchemaMapping(typeName = "Compte", field = "soldeActuel")
    public double soldeActuel(Compte compte) {
        double total = compte.getSolde();
        for (Transaction t : transactionRepository.findByCompte(compte)) {
            if (t.getType() == TypeTransaction.DEPOT) {
                total += t.getMontant();
            } else {
                total -= t.getMontant();
            }
        }
        return total;
    }
}
package com.projet.graph;

import com.projet.graph.entities.Compte;
import com.projet.graph.entities.TypeCompte;
import com.projet.graph.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.Date;

@SpringBootApplication
public class BanqueServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BanqueServiceApplication.class, args);
	}
	@Bean
	CommandLineRunner init(CompteRepository compteRepository) {
		return args -> {
			String date = LocalDate.now().toString(); // ex : "2026-12-01"

			compteRepository.save(new Compte(null, 1500.0, date, TypeCompte.COURANT));
			compteRepository.save(new Compte(null, 8200.0, date, TypeCompte.EPARGNE));
			compteRepository.save(new Compte(null, 320.5, date, TypeCompte.COURANT));
			compteRepository.save(new Compte(null, 15000.0, date, TypeCompte.EPARGNE));
			compteRepository.save(new Compte(null, 4750.75, date, TypeCompte.COURANT));
		};
	}
}

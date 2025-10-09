package com.example.backendspring;

import com.example.backendspring.entities.Role;
import com.example.backendspring.entities.User;
import com.example.backendspring.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.SecureRandom;
import java.util.Optional;

@SpringBootApplication
@RequiredArgsConstructor
public class BackendspringApplication implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public static void main(String[] args) {
		SpringApplication.run(BackendspringApplication.class, args);
	}

	@Override
	public void run(String... args) {
		// Vérifier si un compte admin existe déjà
		Optional<User> adminAccount = Optional.ofNullable(userRepository.findByRole(Role.ADMIN));

		if (adminAccount.isEmpty()) {
			// Générer un mot de passe aléatoire sécurisé
			String randomPassword = generateSecurePassword(12);

			User user = new User();
			user.setEmail("admin@gmail.com");
			user.setFirstname("admin");
			user.setLastname("admin");
			user.setRole(Role.ADMIN);
			user.setPassword(passwordEncoder.encode(randomPassword));
			userRepository.save(user);

			System.out.println("Compte admin créé avec succès !");
			System.out.println("Email : admin@gmail.com");
			System.out.println("Mot de passe temporaire : " + randomPassword);
			System.out.println("⚠️ Veuillez changer ce mot de passe dès la première connexion.");
		} else {
			System.out.println("Un compte admin existe déjà.");
		}
	}

	// Générateur de mot de passe aléatoire sécurisé
	private String generateSecurePassword(int length) {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%&*!";
		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < length; i++) {
			int index = random.nextInt(chars.length());
			sb.append(chars.charAt(index));
		}

		return sb.toString();
	}
}


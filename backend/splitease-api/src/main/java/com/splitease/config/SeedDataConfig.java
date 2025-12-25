package com.splitease.config;

import com.splitease.expenses.domain.Expense;
import com.splitease.expenses.dto.CreateExpenseRequest;
import com.splitease.expenses.service.ExpenseService;
import com.splitease.groups.dto.CreateGroupRequest;
import com.splitease.groups.service.GroupService;
import com.splitease.settlements.dto.CreateSettlementRequest;
import com.splitease.settlements.domain.Settlement;
import com.splitease.settlements.service.SettlementService;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SeedDataConfig {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    @ConditionalOnProperty(name = "app.seed-data.enabled", havingValue = "true")
    public CommandLineRunner seedData(GroupService groupService, 
                                       ExpenseService expenseService,
                                       SettlementService settlementService) {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Database already has data, skipping seed");
                return;
            }
            
            log.info("Seeding demo data...");
            
            // Create demo users
            User alice = createUser("alice@demo.com", "Alice Smith", "password123");
            User bob = createUser("bob@demo.com", "Bob Johnson", "password123");
            User carol = createUser("carol@demo.com", "Carol Williams", "password123");
            User dave = createUser("dave@demo.com", "Dave Brown", "password123");
            
            log.info("Created demo users: alice, bob, carol, dave (password: password123)");
            
            // Create groups
            var tripGroup = groupService.createGroup(alice.getId(), 
                new CreateGroupRequest("Beach Trip 🏖️", "Summer vacation expenses", "USD", 
                    List.of(bob.getId(), carol.getId())));
            
            var houseGroup = groupService.createGroup(bob.getId(),
                new CreateGroupRequest("Apartment 🏠", "Shared apartment expenses", "USD",
                    List.of(alice.getId(), dave.getId())));
            
            log.info("Created demo groups: Beach Trip, Apartment");
            
            // Create expenses for Beach Trip
            expenseService.createExpense(alice.getId(), new CreateExpenseRequest(
                "Hotel booking", 45000L, "USD", LocalDate.now().minusDays(5),
                tripGroup.getId(), Expense.SplitType.EQUAL, "Accommodation", null, null,
                List.of(new CreateExpenseRequest.PayerShare(alice.getId(), 45000L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(carol.getId(), null, null, null)
                )
            ));
            
            expenseService.createExpense(bob.getId(), new CreateExpenseRequest(
                "Dinner at Seaside", 12500L, "USD", LocalDate.now().minusDays(4),
                tripGroup.getId(), Expense.SplitType.EQUAL, "Food", null, null,
                List.of(new CreateExpenseRequest.PayerShare(bob.getId(), 12500L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(carol.getId(), null, null, null)
                )
            ));
            
            expenseService.createExpense(carol.getId(), new CreateExpenseRequest(
                "Beach equipment rental", 7500L, "USD", LocalDate.now().minusDays(3),
                tripGroup.getId(), Expense.SplitType.EQUAL, "Entertainment", null, null,
                List.of(new CreateExpenseRequest.PayerShare(carol.getId(), 7500L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(carol.getId(), null, null, null)
                )
            ));
            
            // Create expenses for Apartment
            expenseService.createExpense(bob.getId(), new CreateExpenseRequest(
                "Monthly rent", 150000L, "USD", LocalDate.now().minusDays(10),
                houseGroup.getId(), Expense.SplitType.EQUAL, "Rent", null, null,
                List.of(new CreateExpenseRequest.PayerShare(bob.getId(), 150000L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(dave.getId(), null, null, null)
                )
            ));
            
            expenseService.createExpense(alice.getId(), new CreateExpenseRequest(
                "Electricity bill", 8500L, "USD", LocalDate.now().minusDays(7),
                houseGroup.getId(), Expense.SplitType.EQUAL, "Utilities", null, null,
                List.of(new CreateExpenseRequest.PayerShare(alice.getId(), 8500L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(dave.getId(), null, null, null)
                )
            ));
            
            expenseService.createExpense(dave.getId(), new CreateExpenseRequest(
                "Groceries", 15000L, "USD", LocalDate.now().minusDays(2),
                houseGroup.getId(), Expense.SplitType.EQUAL, "Food", null, null,
                List.of(new CreateExpenseRequest.PayerShare(dave.getId(), 15000L)),
                List.of(
                    new CreateExpenseRequest.ParticipantShare(alice.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(bob.getId(), null, null, null),
                    new CreateExpenseRequest.ParticipantShare(dave.getId(), null, null, null)
                )
            ));
            
            // Create a settlement
            settlementService.createSettlement(carol.getId(), new CreateSettlementRequest(
                alice.getId(), 10000L, "USD", tripGroup.getId(), 
                LocalDate.now().minusDays(1), "Partial payment for hotel", Settlement.PaymentMethod.VENMO
            ));
            
            log.info("Created demo expenses and settlements");
            log.info("Seed data complete! Login with alice@demo.com / password123");
        };
    }
    
    private User createUser(String email, String name, String password) {
        User user = User.builder()
                .email(email)
                .name(name)
                .passwordHash(passwordEncoder.encode(password))
                .defaultCurrency("USD")
                .locale("en-US")
                .build();
        return userRepository.save(user);
    }
}

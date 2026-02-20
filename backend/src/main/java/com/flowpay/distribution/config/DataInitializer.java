
package com.flowpay.distribution.config;

import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.model.Agent;
import com.flowpay.distribution.model.Customer;
import com.flowpay.distribution.model.Team;
import com.flowpay.distribution.repository.AgentRepository;
import com.flowpay.distribution.repository.CustomerRepository;
import com.flowpay.distribution.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final TeamRepository teamRepository;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;

    @Bean
    @Profile("dev") // Apenas no perfil dev (H2)
    public CommandLineRunner initializeData() {
        return args -> {
            log.info("Inicializando dados de desenvolvimento...");

            // Criação dos times
            Team teamCartoes = Team.builder()
                    .type(TeamType.CARTOES)
                    .name("Time de Cartões")
                    .build();

            Team teamEmprestimos = Team.builder()
                    .type(TeamType.EMPRESTIMOS)
                    .name("Time de Empréstimos")
                    .build();

            Team teamOutros = Team.builder()
                    .type(TeamType.OUTROS)
                    .name("Time de Outros Assuntos")
                    .build();

            teamRepository.save(teamCartoes);
            teamRepository.save(teamEmprestimos);
            teamRepository.save(teamOutros);

            // Criação de agentes
            agentRepository.save(Agent.builder().name("João Silva").team(teamCartoes).build());
            agentRepository.save(Agent.builder().name("Maria Santos").team(teamCartoes).build());
            agentRepository.save(Agent.builder().name("Pedro Costa").team(teamCartoes).build());

            agentRepository.save(Agent.builder().name("Ana Oliveira").team(teamEmprestimos).build());
            agentRepository.save(Agent.builder().name("Carlos Ferreira").team(teamEmprestimos).build());
            agentRepository.save(Agent.builder().name("Juliana Lima").team(teamEmprestimos).build());

            agentRepository.save(Agent.builder().name("Roberto Alves").team(teamOutros).build());
            agentRepository.save(Agent.builder().name("Fernanda Souza").team(teamOutros).build());

            // Criação de clientes
            customerRepository.save(Customer.builder()
                    .name("Cliente Teste 1")
                    .email("cliente1@example.com")
                    .build());
            customerRepository.save(Customer.builder()
                    .name("Cliente Teste 2")
                    .email("cliente2@example.com")
                    .build());
            customerRepository.save(Customer.builder()
                    .name("Cliente Teste 3")
                    .email("cliente3@example.com")
                    .build());

            log.info("Dados de desenvolvimento inicializados com sucesso!");
        };
    }
}

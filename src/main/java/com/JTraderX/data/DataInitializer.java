package com.JTraderX.data;


import com.JTraderX.model.Role;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.repository.RoleRepository;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.repository.WalletRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Transactional
@Component
public class DataInitializer implements ApplicationListener<ApplicationReadyEvent> {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final WalletRepository walletRepository;
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        Set<String> defaultRole= Set.of("ROLE_USER", "ROLE_ADMIN");
        createDefaultRole(defaultRole);
        createDefaultAdminIfNotExits();
    }
    private void createDefaultRole(Set<String> roles){
        roles.stream().filter(role -> Optional.ofNullable(roleRepository.findByName(role))
                .isEmpty()).map(Role:: new).forEach(roleRepository::save);
    }

    private void createDefaultAdminIfNotExits(){
        Role adminRole = Optional.ofNullable(roleRepository.findByName("ROLE_ADMIN"))
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        for (int i = 1; i<=3; i++){
            String defaultEmail = "admin"+i+"@gmail.com";
            if (userRepository.existsByEmail(defaultEmail)){
                continue;
            }
            User user = new User();
            user.setFullName("ADMIN");
            user.setEmail(defaultEmail);
            user.setPassword(passwordEncoder.encode("Long123456@"));
            user.setRoles(Set.of(adminRole));
            Wallet wallet = new Wallet();
            wallet.setUser(user);
            wallet.setBalance(BigDecimal.valueOf(100000000.0));
            walletRepository.save(wallet);
            userRepository.save(user);



        }



    }


}

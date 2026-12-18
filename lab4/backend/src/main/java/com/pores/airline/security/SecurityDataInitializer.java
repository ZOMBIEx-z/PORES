package com.pores.airline.security;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.CharterRequestDao;
import com.pores.airline.dao.UserDao;
import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.CharterStatus;
import com.pores.airline.domain.UserAccount;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class SecurityDataInitializer implements ApplicationRunner {

    private final UserDao userDao;
    private final AircraftDao aircraftDao;
    private final CharterRequestDao charterRequestDao;
    private final PasswordEncoder passwordEncoder;

    public SecurityDataInitializer(
            UserDao userDao,
            AircraftDao aircraftDao,
            CharterRequestDao charterRequestDao,
            PasswordEncoder passwordEncoder
    ) {
        this.userDao = userDao;
        this.aircraftDao = aircraftDao;
        this.charterRequestDao = charterRequestDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!userDao.existsByUsername("admin")) {
            userDao.createWithRoles(
                    "admin",
                    "admin@pores.local",
                    "Администратор флота",
                    passwordEncoder.encode("admin123"),
                    List.of("ROLE_ADMIN", "ROLE_USER")
            );
        }

        UserAccount demoUser = userDao.findByUsername("user").orElseGet(() ->
                userDao.createWithRoles(
                        "user",
                        "user@pores.local",
                        "Иван Петров",
                        passwordEncoder.encode("user123"),
                        List.of("ROLE_USER")
                )
        );

        if (charterRequestDao.count() == 0) {
            List<Aircraft> activeAircraft = aircraftDao.findAll().stream()
                    .filter(a -> a.getStatus() == AircraftStatus.ACTIVE)
                    .toList();
            if (!activeAircraft.isEmpty()) {
                Aircraft first = activeAircraft.get(0);
                charterRequestDao.create(
                        demoUser.getId(),
                        first.getId(),
                        LocalDate.now().plusDays(14),
                        Math.min(120, Math.max(0, first.getPassengerCapacity())),
                        Math.min(2.5, first.getCargoCapacityTons()),
                        "MSQ",
                        "IST",
                        "Корпоративный чартер",
                        CharterStatus.APPROVED
                );
            }
            if (activeAircraft.size() > 1) {
                Aircraft second = activeAircraft.get(1);
                charterRequestDao.create(
                        demoUser.getId(),
                        second.getId(),
                        LocalDate.now().plusDays(30),
                        Math.min(80, Math.max(0, second.getPassengerCapacity())),
                        Math.min(1.0, second.getCargoCapacityTons()),
                        "MSQ",
                        "TBS",
                        "Ожидает подтверждения диспетчера",
                        CharterStatus.PENDING
                );
            }
        }
    }
}

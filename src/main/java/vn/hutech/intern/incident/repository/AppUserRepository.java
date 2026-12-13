package vn.hutech.intern.incident.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hutech.intern.incident.domain.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
}

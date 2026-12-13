package vn.hutech.intern.incident.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.hutech.intern.incident.domain.AppUser;
import vn.hutech.intern.incident.repository.AppUserRepository;

import java.util.Arrays;
import java.util.List;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

        List<SimpleGrantedAuthority> authorities = Arrays.stream(appUser.getRoles().split(","))
            .map(String::trim)
            .filter(r -> !r.isEmpty())
            .map(SimpleGrantedAuthority::new)
            .toList();

        return User.builder()
            .username(appUser.getUsername())
            .password(appUser.getPasswordHash())
            .authorities(authorities)
            .disabled(!appUser.isEnabled())
            .build();
    }
}

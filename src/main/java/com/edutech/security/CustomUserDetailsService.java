package com.edutech.security;
import com.edutech.users.entity.User;
import com.edutech.users.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*; import org.springframework.stereotype.Service;
import java.util.List;

@Service public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepo;
    public CustomUserDetailsService(UserRepository userRepo){ this.userRepo=userRepo; }
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u=userRepo.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("User not found"));
        return new org.springframework.security.core.userdetails.User(u.getEmail(), u.getPassword(), List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name())));
    }
}

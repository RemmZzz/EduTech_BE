package com.edutech.security.oauth2;
import com.edutech.users.entity.User;
import com.edutech.users.enums.*;
import com.edutech.users.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository repo; public CustomOAuth2UserService(UserRepository repo){ this.repo=repo; }
    @Override
    public OAuth2User loadUser(OAuth2UserRequest r){ OAuth2User u=super.loadUser(r);
        String email=u.getAttribute("email"); String name=u.getAttribute("name"); String picture=u.getAttribute("picture");
        repo.findByEmail(email).orElseGet(() -> repo.save(User.builder().email(email).fullName(name).avatarUrl(picture).role(Role.USER).status(UserStatus.ACTIVE).password("{noop}oauth2-user").build()));
        return u; }
}

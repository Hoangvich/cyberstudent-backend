package com.example.cyberstudent.security;

import com.example.cyberstudent.entity.Role;
import com.example.cyberstudent.entity.UserAccount;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


public class UserPrincipal implements UserDetails {

    private final Long   id;
    private final String username;
    private final String password;
    private final Role   role;
    private final String maGv;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(UserAccount user) {
        this.id         = user.getId();
        this.username   = user.getUsername();
        this.password   = user.getPassword();
        this.role       = user.getRole();
        this.maGv       = user.getMaGv();
        
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getTenRole()));
            user.getRole().getPermissions().forEach(p -> 
                authorities.add(new SimpleGrantedAuthority(p.getMaQuyen()))
            );
        }
        this.authorities = authorities;
    }

    public Long   getId()   { return id; }
    public Role   getRole() { return role; }
    public String getMaGv() { return maGv; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String  getPassword()             { return password; }
    @Override public String  getUsername()             { return username; }
    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()               { return true; }
}

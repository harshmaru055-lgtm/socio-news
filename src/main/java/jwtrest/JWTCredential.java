package jwtrest;

import java.util.Set;

public class JWTCredential {
    private final String subject;
    private final Set<String> roles;

    public JWTCredential(String subject, Set<String> roles) {
        this.subject = subject;
        this.roles = roles;
    }

    public String getSubject() { return subject; }
    public Set<String> getRoles() { return roles; }
}

package record;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Set;
import jakarta.security.enterprise.CallerPrincipal;

@Named
@SessionScoped
public class KeepRecord implements Serializable {
    private CallerPrincipal principal;
    private Set<String> roles;
    private String token;
    private String email;
    private String password;

    public CallerPrincipal getPrincipal() { return principal; }
    public void setPrincipal(CallerPrincipal principal) { this.principal = principal; }

    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public void reset() {
        principal = null;
        roles = null;
        token = null;
        email = null;
        password = null;
    }
}

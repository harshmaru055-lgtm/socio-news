package config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "jdbc/nixo",
        callerQuery = "SELECT password FROM users WHERE email = ?",
        groupsQuery = "SELECT r.role_name FROM role_master r JOIN users u ON u.role_id = r.role_id WHERE u.email = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class,
        priority = 30
)
@ApplicationScoped
public class NixoSecurityConfig {
}

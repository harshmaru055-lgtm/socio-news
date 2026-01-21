package config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.CredentialValidationResult.Status;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "jdbc/nixo",
        callerQuery = "SELECT password FROM users WHERE email = ?",
        groupsQuery = "SELECT rm.role_name FROM role_master rm JOIN users u ON u.role_id = rm.role_id WHERE u.email = ?",
        priority = 10
)
@ApplicationScoped
public class Project {

}

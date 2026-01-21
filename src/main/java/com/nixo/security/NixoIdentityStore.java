package com.nixo.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.ejb.EJB;

import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;

import com.nixo.ejb.impl.UserBeanLocal;
import com.nixo.entity.Users;

import java.util.HashSet;
import java.util.Set;

@Named
@RequestScoped   
public class NixoIdentityStore implements IdentityStore {

    @EJB
    private UserBeanLocal userBean;   

    @Override
    public CredentialValidationResult validate(Credential credential) {

        if (!(credential instanceof UsernamePasswordCredential)) {
            return CredentialValidationResult.NOT_VALIDATED_RESULT;
        }

        UsernamePasswordCredential c = (UsernamePasswordCredential) credential;

        Users user = userBean.login(c.getCaller(), c.getPasswordAsString());

        if (user == null) {
            return CredentialValidationResult.INVALID_RESULT;
        }

        Set<String> roles = new HashSet<>();
        roles.add(user.getRoleId().getRoleName());

        return new CredentialValidationResult(user.getEmail(), roles);
    }
}

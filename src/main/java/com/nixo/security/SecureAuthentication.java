package com.nixo.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import jakarta.security.enterprise.AuthenticationException;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;

import jakarta.security.enterprise.credential.Password;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStoreHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jwtrest.TokenProvider;
import jwtrest.JWTCredential;
import record.KeepRecord;

import java.io.IOException;
import java.util.Set;

@Named
@RequestScoped
public class SecureAuthentication implements HttpAuthenticationMechanism {

    @Inject
    private IdentityStoreHandler handler;

    @Inject
    private TokenProvider tokenProvider;

    @Inject
    private KeepRecord keepRecord;



    
    @Override
    public AuthenticationStatus validateRequest(HttpServletRequest req,
                                                HttpServletResponse res,
                                                HttpMessageContext ctx)
            throws AuthenticationException {

        try {

            if (req.getRequestURI().contains("logout")) {
                req.logout();
                keepRecord.reset();
                res.sendRedirect(req.getContextPath() + "/pages/login.xhtml");
                return ctx.doNothing();
            }


            String email = req.getParameter("email");
            String password = req.getParameter("password");

            if (email != null && password != null) {

                System.out.println("[SecureAuth] Login attempt: " + email);

                UsernamePasswordCredential cred =
                        new UsernamePasswordCredential(email, new Password(password));

                CredentialValidationResult result = handler.validate(cred);

                if (result.getStatus() == CredentialValidationResult.Status.VALID) {

                    Set<String> roles = result.getCallerGroups();

                    // Generate JWT
                    String jwt = tokenProvider.createToken(email, roles, false);
                    keepRecord.setEmail(email);
                    keepRecord.setPassword(password);
                    keepRecord.setPrincipal(result.getCallerPrincipal());
                    keepRecord.setRoles(roles);
                    keepRecord.setToken(jwt);

                    ctx.notifyContainerAboutLogin(result.getCallerPrincipal(), roles);

                    if (roles.contains("admin")) {
                        res.sendRedirect(req.getContextPath() + "/pages/feed.xhtml");
                    } else {
                        res.sendRedirect(req.getContextPath() + "/pages/feed.xhtml");
                    }

                    return AuthenticationStatus.SUCCESS;
                }

                req.setAttribute("loginError", "Invalid credentials");
                req.getServletContext()
                        .getRequestDispatcher("/pages/login.xhtml")
                        .forward(req, res);

                return ctx.doNothing();
            }


            String authHeader = req.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (tokenProvider.validateToken(token)) {

                    JWTCredential cred = tokenProvider.getCredential(token);

                    ctx.notifyContainerAboutLogin(
                            cred.getSubject(),
                            cred.getRoles()
                    );
                    return AuthenticationStatus.SUCCESS;
                }
            }

        } catch (IOException | ServletException e) {
            throw new AuthenticationException(e);
        }

        return ctx.doNothing();
    }
}

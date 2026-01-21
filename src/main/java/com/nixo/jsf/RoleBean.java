package com.nixo.jsf;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import java.util.Map;
import jwtrest.TokenProvider;
import com.nixo.ejb.impl.UserBeanLocal;
import com.nixo.entity.Users;
import jakarta.ejb.EJB;

@Named
@RequestScoped
public class RoleBean {

    @Inject
    private TokenProvider provider;

    @EJB
    private UserBeanLocal userBean;

    private Users cachedUser;

    public String getRole() {
        try {
            HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance()
                    .getExternalContext().getRequest();

            Cookie[] cookies = req.getCookies();
            if (cookies == null) {
                System.out.println("ROLEBEAN: No cookies found");
                return null;
            }

            for (Cookie c : cookies) {
                if (c.getName().equals("JWT_TOKEN")) {
                    String token = c.getValue();
                    System.out.println("ROLEBEAN: Token = " + token);

                    var cred = provider.getCredential(token);

                    System.out.println("ROLEBEAN: Roles = " + cred.getRoles());

                    return cred.getRoles().stream().findFirst().orElse(null);
                }
            }

            System.out.println("ROLEBEAN: JWT cookie not found");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Users getCurrentUser() {
        if (cachedUser != null) {
            return cachedUser;
        }

        try {
            HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance()
                    .getExternalContext().getRequest();

            Cookie[] cookies = req.getCookies();
            if (cookies == null) {
                return null;
            }

            for (Cookie c : cookies) {
                if ("JWT_TOKEN".equals(c.getName())) {
                    String token = c.getValue();
                    var cred = provider.getCredential(token);
                    String email = cred.getSubject();
                    cachedUser = userBean.findByEmail(email);
                    return cachedUser;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCurrentUserName() {
        Users u = getCurrentUser();
        return (u != null ? u.getName() : "Guest");
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(getRole());
    }

    public boolean isSharer() {
        return "sharer".equalsIgnoreCase(getRole());
    }

    public boolean isReceiver() {
        return "receiver".equalsIgnoreCase(getRole());
    }

    // Access checks
    public void checkAdminAccess() {
        if (!isAdmin()) {
            redirectUnauthorized();
        }
    }

    public void checkSharerAccess() {
        if (!isSharer()) {
            redirectUnauthorized();
        }
    }

    public void checkReceiverAccess() {
        if (!isReceiver()) {
            redirectUnauthorized();
        }
    }

    private void redirectUnauthorized() {
        try {
            FacesContext.getCurrentInstance().getExternalContext()
                    .redirect("unauthorized.xhtml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void logout() {
        try {
            FacesContext fc = FacesContext.getCurrentInstance();
            ExternalContext ec = fc.getExternalContext();

            ec.addResponseCookie("JWT_TOKEN", "",
                    Map.of("path", "/", "maxAge", 0));

            ec.redirect("login.xhtml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void checkLogin() {
    try {
        Users u = getCurrentUser();
        if (u == null) {
            FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .redirect("login.xhtml");
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}


}

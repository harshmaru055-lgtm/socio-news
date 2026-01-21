package com.nixo.jsf;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;


@Named
@RequestScoped
public class LoginBean {

    private String email;
    private String password;

    @Inject
    private jakarta.servlet.http.HttpServletRequest request;

    public String login() {
        try {

            request.login(email, password);
            return "/pages/feed.xhtml?faces-redirect=true";

        } catch (Exception e) {
            jakarta.faces.context.FacesContext
                    .getCurrentInstance()
                    .addMessage(null,
                            new jakarta.faces.application.FacesMessage("Invalid credentials"));

            return null; 
        }
    }

    public String logout() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        HttpServletResponse resp = (HttpServletResponse) ctx.getExternalContext().getResponse();

        Cookie cookie = new Cookie("JWT_TOKEN", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        resp.addCookie(cookie);

        return "/pages/login.xhtml?faces-redirect=true";
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

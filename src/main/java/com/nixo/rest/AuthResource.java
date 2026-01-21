package com.nixo.rest;

import com.nixo.ejb.impl.UserBeanLocal;
import com.nixo.entity.Users;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import jwtrest.TokenProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final String COOKIE_NAME = "JWT_TOKEN";
    private static final int COOKIE_AGE = 8 * 60 * 60;        // 8 hours
    private static final int COOKIE_AGE_REMEMBER = 24 * 60 * 60; // 24 hours

    @EJB
    private UserBeanLocal userBean;

    @Inject
    private TokenProvider tokenProvider;

    public static class RegisterReq {
        public String name;
        public String email;
        public String password;
    }

    @POST
    @Path("register")
    public Response register(RegisterReq req) {

        if (req == null || req.email == null || req.password == null || req.name == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing fields"))
                    .build();
        }

        Users u = userBean.register(req.name.trim(), req.email.trim(), req.password);

        if (u == null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Email already exists"))
                    .build();
        }

        UserDTO dto = new UserDTO(
                u.getUserId(), u.getName(), u.getEmail(),
                u.getRoleId() != null ? u.getRoleId().getRoleName() : null,
                u.getStatus()
        );

        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    public static class LoginReq {
        public String email;
        public String password;
        public Boolean rememberMe;
    }

    @POST
    @Path("login")
    public Response login(LoginReq req) {

        if (req == null || req.email == null || req.password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing fields"))
                    .build();
        }

        Users u = userBean.login(req.email.trim(), req.password);

        if (u == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid credentials"))
                    .build();
        }

        String roleName = u.getRoleId() != null ?
                u.getRoleId().getRoleName() : "receiver";

        Set<String> authorities = Set.of(roleName);

        boolean remember = req.rememberMe != null ? req.rememberMe : false;

        String token = tokenProvider.createToken(
                u.getEmail(), authorities, remember
        );

        Map<String, Object> json = new HashMap<>();
        json.put("status", "ok");
        json.put("token", token);
        json.put("user", new UserDTO(
                u.getUserId(), u.getName(), u.getEmail(), roleName, u.getStatus()
        ));

        int maxAge = remember ? COOKIE_AGE_REMEMBER : COOKIE_AGE;

        NewCookie cookie = new NewCookie(
                COOKIE_NAME,
                token,
                "/",
                null,
                null,
                maxAge,
                false,
                true
        );

        String manualCookie = COOKIE_NAME + "=" + token +
                "; Path=/" +
                "; Max-Age=" + maxAge +
                "; HttpOnly" +
                "; SameSite=Lax";

        Response.ResponseBuilder rb = Response.ok(json)
                .cookie(cookie)
                .header("Set-Cookie", manualCookie);

        return rb.build();
    }

    @GET
    @Path("user/{id}")
    public Response getUser(@PathParam("id") int id) {
        Users u = userBean.findById(id);
        if (u == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        UserDTO dto = new UserDTO(
                u.getUserId(), u.getName(), u.getEmail(),
                u.getRoleId() != null ? u.getRoleId().getRoleName() : null,
                u.getStatus()
        );
        return Response.ok(dto).build();
    }

    @GET
    @Path("users")
    public Response allUsers() {
        var list = userBean.getAllUsers();

        var dtoList = list.stream().map(u ->
                new UserDTO(
                        u.getUserId(), u.getName(), u.getEmail(),
                        u.getRoleId() != null ? u.getRoleId().getRoleName() : null,
                        u.getStatus()
                )
        ).toList();

        return Response.ok(dtoList).build();
    }
}

package com.nixo.ejb.impl;

import com.nixo.entity.RoleMaster;
import com.nixo.entity.Users;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.Date;
import java.util.List;

@Stateless
public class UserBean implements UserBeanLocal {

    @PersistenceContext(unitName = "NixoPU")
    private EntityManager em;

    @Override
    public Users register(String name, String email, String password) {

        TypedQuery<Users> q = em.createQuery("SELECT u FROM Users u WHERE u.email = :e", Users.class);
        q.setParameter("e", email);
        List<Users> ex = q.getResultList();
        if (!ex.isEmpty()) {
            return null; 
        }

        RoleMaster role = em.find(RoleMaster.class, 3);
        Users u = new Users();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        u.setStatus("active");
        u.setCreatedAt(new Date());
        u.setUpdatedAt(new Date());
        if (role != null) {
            u.setRoleId(role);
        }
        em.persist(u);
        return u;
    }

    @Override
    public Users login(String email, String password) {
        System.out.println("USERBEAN LOGIN :: raw email=[" + email + "], raw password=[" + password + "]");

        if (email == null || password == null) {
            System.out.println("USERBEAN LOGIN :: null email or password");
            return null;
        }

        email = email.trim();
        password = password.trim();

        System.out.println("USERBEAN LOGIN :: trimmed email=[" + email + "], trimmed password=[" + password + "]");

        TypedQuery<Users> q = em.createQuery("SELECT u FROM Users u WHERE u.email = :e", Users.class);
        q.setParameter("e", email);
        List<Users> res = q.getResultList();
        System.out.println("USERBEAN LOGIN :: found users by email = " + res.size());

        if (res.isEmpty()) {
            System.out.println("USERBEAN LOGIN :: no user with this email");
            return null;
        }

        Users u = res.get(0);
        System.out.println("USERBEAN LOGIN :: db password=[" + u.getPassword() + "], status=[" + u.getStatus() + "]");

        if (!u.getPassword().equals(password)) {
            System.out.println("USERBEAN LOGIN :: password mismatch");
            return null;
        }

        System.out.println("USERBEAN LOGIN :: success for userId=" + u.getUserId());
        return u;
    }

    @Override
    public Users findById(int id) {
        return em.find(Users.class, id);
    }

    @Override
    public Users findByEmail(String email) {
        TypedQuery<Users> q = em.createQuery("SELECT u FROM Users u WHERE u.email = :e", Users.class);
        q.setParameter("e", email);
        List<Users> res = q.getResultList();
        return res.isEmpty() ? null : res.get(0);
    }

    @Override
    public List<Users> getAllUsers() {
        return em.createQuery("SELECT u FROM Users u ORDER BY u.userId", Users.class).getResultList();
    }

    @Override
    public void changeStatus(int userId, String status) {
        Users u = em.find(Users.class, userId);
        if (u != null) {
            u.setStatus(status);
            u.setUpdatedAt(new Date());
            em.merge(u);
        }
    }

    @Override
    public void setUserRole(int userId, int roleId) {
        Users u = em.find(Users.class, userId);
        RoleMaster r = em.find(RoleMaster.class, roleId);
        if (u != null && r != null) {
            u.setRoleId(r);
            em.merge(u);
        }
    }
}

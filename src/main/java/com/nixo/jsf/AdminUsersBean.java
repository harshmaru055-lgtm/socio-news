package com.nixo.jsf;

import com.nixo.entity.Users;
import com.nixo.entity.RoleMaster;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@Named("adminUsersBean")
@RequestScoped
public class AdminUsersBean {

    @PersistenceContext
    private EntityManager em;

    private String keyword;


    public List<Users> getAllUsers() {

        if (keyword == null || keyword.trim().isEmpty()) {
            return em.createQuery(
                    "SELECT u FROM Users u ORDER BY u.createdAt DESC",
                    Users.class
            ).getResultList();
        }

        return em.createQuery(
                "SELECT u FROM Users u "
                + "WHERE LOWER(u.name) LIKE :kw OR LOWER(u.email) LIKE :kw "
                + "ORDER BY u.createdAt DESC",
                Users.class
        )
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }

    public void search() {

    }

    @Transactional
    public void toggleStatus(Integer userId) {
        Users u = em.find(Users.class, userId);
        if (u != null) {
            if ("active".equalsIgnoreCase(u.getStatus())) {
                u.setStatus("inactive");
            } else {
                u.setStatus("active");
            }
            em.merge(u);
        }
    }


    @Transactional
    public void toggleRole(Integer userId) {
        Users u = em.find(Users.class, userId);
        if (u == null) {
            return;
        }

        RoleMaster receiver = em.createQuery(
                "SELECT r FROM RoleMaster r WHERE LOWER(r.roleName) = 'receiver'",
                RoleMaster.class
        ).getSingleResult();

        RoleMaster sharer = em.createQuery(
                "SELECT r FROM RoleMaster r WHERE LOWER(r.roleName) = 'sharer'",
                RoleMaster.class
        ).getSingleResult();

        if (u.getRoleId().getRoleName().equalsIgnoreCase("receiver")) {
            u.setRoleId(sharer);
        } else {
            u.setRoleId(receiver);
        }

        em.merge(u);
    }

    @Transactional
    public void deleteUser(Integer userId) {
        Users user = em.find(Users.class, userId);
        if (user != null) {
            em.remove(user);
        }
    }
    
    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}

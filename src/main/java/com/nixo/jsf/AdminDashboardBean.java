package com.nixo.jsf;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Named("adminDashboardBean")
@RequestScoped
public class AdminDashboardBean {

    @PersistenceContext
    private EntityManager em;

    private long totalUsers;
    private long totalNews;
    private long activeSharers;
    private long pendingSharerRequests;

    public void load() {


        totalUsers = em.createQuery(
                "SELECT COUNT(u) FROM Users u",
                Long.class
        ).getSingleResult();

        totalNews = em.createQuery(
                "SELECT COUNT(n) FROM News n",
                Long.class
        ).getSingleResult();

        activeSharers = em.createQuery(
                "SELECT COUNT(u) FROM Users u WHERE LOWER(u.roleId.roleName) = 'sharer'",
                Long.class
        ).getSingleResult();

        pendingSharerRequests = em.createQuery(
                "SELECT COUNT(r) FROM SharerRequests r WHERE LOWER(r.status) = 'pending'",
                Long.class
        ).getSingleResult();
    }



    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalNews() {
        return totalNews;
    }

    public long getActiveSharers() {
        return activeSharers;
    }

    public long getPendingSharerRequests() {
        return pendingSharerRequests;
    }
}

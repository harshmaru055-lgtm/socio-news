package com.nixo.ejb.impl;

import com.nixo.entity.SharerRequests;
import com.nixo.entity.Users;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.Date;
import java.util.List;

@Stateless
public class SharerRequestBean implements SharerRequestBeanLocal {

    @PersistenceContext(unitName = "NixoPU")
    private EntityManager em;

    @EJB
    private UserBeanLocal userBean;

    @Override
    public boolean hasPendingRequest(int userId) {
        Long count = em.createQuery(
                "SELECT COUNT(r) FROM SharerRequests r "
                + "WHERE r.userId.userId = :uid AND r.status = :st",
                Long.class)
                .setParameter("uid", userId)
                .setParameter("st", "PENDING")
                .getSingleResult();
        return count > 0;
    }

    @Override
    public SharerRequests submitRequest(int userId, String reason) {
        Users u = em.find(Users.class, userId);
        if (u == null) {
            return null;
        }
        SharerRequests r = new SharerRequests();
        r.setUserId(u);
        r.setReason(reason);
        r.setStatus("pending");
        r.setCreatedAt(new Date());
        em.persist(r);
        return r;
    }

    @Override
    public SharerRequests findById(int id) {
        return em.find(SharerRequests.class, id);
    }

    @Override
    public List<SharerRequests> getPendingRequests() {
        return em.createQuery(
                "SELECT r FROM SharerRequests r WHERE r.status = :st ORDER BY r.createdAt",
                SharerRequests.class)
                .setParameter("st", "PENDING")
                .getResultList();
    }

    @Override
    public String getUserRequestStatus(int userId) {
        List<SharerRequests> list = em.createQuery(
                "SELECT s FROM SharerRequests s WHERE s.userId.userId = :uid ORDER BY s.createdAt DESC", SharerRequests.class)
                .setParameter("uid", userId)
                .setMaxResults(1)
                .getResultList();
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0).getStatus();
    }

    @Override
    public void updateStatus(int requestId, String status) {
        SharerRequests r = em.find(SharerRequests.class, requestId);
        if (r != null) {
            r.setStatus(status);
            em.merge(r);
        }
    }

    @Override
    public void createRequest(int userId, String reason) {
        Users u = em.find(Users.class, userId);
        if (u == null) {
            return;
        }

        if (hasPendingRequest(userId)) {
            return;
        }

        SharerRequests r = new SharerRequests();
        r.setUserId(u);
        r.setReason(reason);
        r.setStatus("PENDING");
        r.setCreatedAt(new Date());
        em.persist(r);
    }

    @Override
    public SharerRequests getLatestRequest(int userId) {
        List<SharerRequests> list = em.createQuery(
                "SELECT r FROM SharerRequests r "
                + "WHERE r.userId.userId = :uid "
                + "ORDER BY r.createdAt DESC",
                SharerRequests.class)
                .setParameter("uid", userId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void approveRequest(int requestId) {
        SharerRequests r = em.find(SharerRequests.class, requestId);
        if (r == null) {
            return;
        }
        r.setStatus("APPROVED");
        em.merge(r);

        int userId = r.getUserId().getUserId();
        userBean.setUserRole(userId, 2);
    }

    @Override
    public void rejectRequest(int requestId) {
        SharerRequests r = em.find(SharerRequests.class, requestId);
        if (r == null) {
            return;
        }
        r.setStatus("REJECTED");
        em.merge(r);
    }

}

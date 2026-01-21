package com.nixo.jsf;

import com.nixo.entity.News;
import com.nixo.entity.Users;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.List;

@Named
@RequestScoped
public class ProfileBean implements Serializable {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private RoleBean roleBean;

    private Users user;
    private long postCount;
    private long likeCount;

    public void load() {

        user = roleBean.getCurrentUser();

        postCount = em.createQuery(
                "SELECT COUNT(n) FROM News n WHERE n.sharerId.userId = :uid",
                Long.class)
                .setParameter("uid", user.getUserId())
                .getSingleResult();

        likeCount = em.createQuery(
                "SELECT COUNT(l) FROM NewsLikes l WHERE l.newsId.sharerId.userId = :uid",
                Long.class)
                .setParameter("uid", user.getUserId())
                .getSingleResult();

    }

    public Users getUser() {
        return user;
    }

    public String getRole() {
        if (roleBean.isAdmin()) {
            return "Admin";
        } else if (roleBean.isSharer()) {
            return "Sharer";
        } else {
            return "Receiver";
        }
    }

    public String getJoinedDate() {
        if (user.getCreatedAt() == null) {
            return "-";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
        return sdf.format(user.getCreatedAt());
    }

    public long getPostCount() {
        return postCount;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public boolean isSharer() {
        return roleBean.isSharer();
    }

    public String getSharerStatus() {
        return roleBean.isSharer() ? "Approved" : "Pending";
    }

    public List<News> getMyNewsSorted() {
        if (user == null || user.getNewsCollection() == null) {
            return List.of();
        }

        return user.getNewsCollection()
                .stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();
    }

}

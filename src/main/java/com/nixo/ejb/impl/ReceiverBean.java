package com.nixo.ejb.impl;

import com.nixo.entity.News;
import com.nixo.entity.NewsLikes;
import com.nixo.entity.NewsReport;
import com.nixo.entity.Users;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;

@Stateless
public class ReceiverBean implements ReceiverBeanLocal {

    @PersistenceContext(unitName = "NixoPU")
    private EntityManager em;

    @Override
    public List<News> getAllNews() {
        return em.createQuery("SELECT n FROM News n ORDER BY n.createdAt DESC", News.class)
                .getResultList();
    }

    @Override
    public List<News> searchNews(String keyword) {
        String kw = (keyword == null ? "" : keyword.trim().toLowerCase());

        return em.createQuery(
                "SELECT n FROM News n "
                + "WHERE LOWER(n.title)   LIKE :kw "
                + "   OR LOWER(n.content) LIKE :kw "
                + "ORDER BY n.createdAt DESC",
                News.class
        )
                .setParameter("kw", "%" + kw + "%")
                .getResultList();
    }

    @Override
    public boolean toggleLike(int userId, int newsId) {
        Users user = em.find(Users.class, userId);
        News news = em.find(News.class, newsId);

        List<NewsLikes> existing = em.createQuery(
                "SELECT nl FROM NewsLikes nl WHERE nl.userId.userId = :uid AND nl.newsId.id = :nid",
                NewsLikes.class)
                .setParameter("uid", userId)
                .setParameter("nid", newsId)
                .getResultList();

        if (!existing.isEmpty()) {

            em.remove(existing.get(0));
            news.setLikes(news.getLikes() - 1);
            em.merge(news);
            return false; 
        }


        NewsLikes nl = new NewsLikes();
        nl.setCreatedAt(new Date());
        nl.setUserId(user);
        nl.setNewsId(news);

        em.persist(nl);

        news.setLikes(news.getLikes() + 1);
        em.merge(news);

        return true;
    }

    @Override
    public int getUserLikeCountOnNews(int userId, int newsId) {
        return em.createQuery(
                "SELECT COUNT(nl) FROM NewsLikes nl WHERE nl.userId.userId = :uid AND nl.newsId.id = :nid",
                Long.class)
                .setParameter("uid", userId)
                .setParameter("nid", newsId)
                .getSingleResult().intValue();
    }

    @Override
    public void reportNews(Integer userId, Integer newsId) {

        Long count = em.createQuery(
                "SELECT COUNT(r) FROM NewsReport r WHERE r.news.id = :nid AND r.user.userId = :uid",
                Long.class)
                .setParameter("nid", newsId)
                .setParameter("uid", userId)
                .getSingleResult();

        if (count > 0) {
            return;
        }

        News news = em.find(News.class, newsId);
        Users user = em.find(Users.class, userId);

        NewsReport r = new NewsReport();
        r.setNews(news);
        r.setUser(user);

        em.persist(r);
    }

    @Override
    public boolean hasUserReported(int userId, int newsId) {
        Long count = em.createQuery(
                "SELECT COUNT(r) FROM NewsReport r "
                + "WHERE r.news.id = :nid AND r.user.userId = :uid",
                Long.class)
                .setParameter("nid", newsId)
                .setParameter("uid", userId)
                .getSingleResult();

        return count > 0;
    }

}

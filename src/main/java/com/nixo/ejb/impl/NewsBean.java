package com.nixo.ejb.impl;

import com.nixo.entity.News;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class NewsBean implements NewsBeanLocal {

    @PersistenceContext(unitName = "NixoPU")
    private EntityManager em;

    @Override
    public List<News> getAllNews() {
        return em.createNamedQuery("News.findAll", News.class).getResultList();
    }

    @Override
    public News findById(Integer id) {
        return em.find(News.class, id);
    }

}
